using Microsoft.Extensions.DependencyInjection;
using Microsoft.Extensions.Hosting;
using Microsoft.Extensions.Logging;
using MulletProof.ByStudents4Students.Application.DTOs.Notifications;
using MulletProof.ByStudents4Students.Application.Interfaces.Repositories.Chats;
using MulletProof.ByStudents4Students.Application.Interfaces.Repositories.Meetings;
using MulletProof.ByStudents4Students.Application.Interfaces.Repositories.Notifications;
using MulletProof.ByStudents4Students.Domain.Entities.Notifications;
using MulletProof.ByStudents4Students.Domain.Entities.Notifications.Enum;

namespace MulletProof.ByStudents4Students.Application.Services
{
    public class MeetingReminderService : BackgroundService
    {
        private readonly IServiceProvider _services;
        private readonly ILogger<MeetingReminderService> _logger;

        // runs every 5 minutes
        private static readonly TimeSpan CheckInterval = TimeSpan.FromMinutes(5);

        // reminders you want (minutes before meeting)
        private static readonly int[] ReminderMinutes = { 60, 30 };

        public MeetingReminderService(IServiceProvider services, ILogger<MeetingReminderService> logger)
        {
            _services = services;
            _logger = logger;
        }

        protected override async Task ExecuteAsync(CancellationToken stoppingToken)
        {
            _logger.LogInformation("MeetingReminderService started");

            // optional: align ticks to wall clock (prevents jitter duplicates)
            await AlignToNextTick(stoppingToken);

            while (!stoppingToken.IsCancellationRequested)
            {
                try
                {
                    await ProcessRemindersAsync(stoppingToken);
                }
                catch (Exception ex)
                {
                    _logger.LogError(ex, "Error processing meeting reminders");
                }

                await Task.Delay(CheckInterval, stoppingToken);
            }

            _logger.LogInformation("MeetingReminderService stopped");
        }

        private async Task ProcessRemindersAsync(CancellationToken ct)
        {
            using var scope = _services.CreateScope();

            var meetingRepo = scope.ServiceProvider.GetRequiredService<IMeetingRepository>();
            var participantRepo = scope.ServiceProvider.GetRequiredService<IMeetingParticipantRepository>();
            var notificationRepo = scope.ServiceProvider.GetRequiredService<INotificationRepository>();
            var realtimeNotifier = scope.ServiceProvider.GetRequiredService<IRealtimeNotifier>();

            // tick window: [now, now+interval)
            var nowUtc = DateTimeOffset.UtcNow;
            var tickEndUtc = nowUtc.Add(CheckInterval);

            // fetch meetings that could possibly trigger in this tick.
            // We need meetings whose start time is within max reminder window.
            var maxMinutes = ReminderMinutes.Max();
            var minMinutes = ReminderMinutes.Min();

            // Any meeting that starts between (now + minMinutes) and (now + maxMinutes + interval)
            // could have a reminder fire during this tick.
            var meetings = await meetingRepo.GetUpcomingMeetingsInRangeAsync(
                nowUtc.AddMinutes(minMinutes),
                nowUtc.AddMinutes(maxMinutes).Add(CheckInterval),
                ct);

            var tz = ResolveBelgradeTimeZone();

            foreach (var meeting in meetings)
            {
                foreach (var minutesBefore in ReminderMinutes)
                {
                    var fireAtUtc = meeting.StartsAt.ToUniversalTime().AddMinutes(-minutesBefore);

                    // Trigger ONLY if the exact fire time falls inside this tick.
                    // This guarantees "at most once per tick", but we still dedupe by DB check below.
                    if (fireAtUtc >= nowUtc && fireAtUtc < tickEndUtc)
                    {
                        await SendReminderOnceAsync(
                            meetingId: meeting.Id,
                            meetingTitle: meeting.Title,
                            meetingStartsAt: meeting.StartsAt,
                            minutesBefore: minutesBefore,
                            tz: tz,
                            participantRepo: participantRepo,
                            notificationRepo: notificationRepo,
                            realtimeNotifier: realtimeNotifier,
                            ct: ct);
                    }
                }
            }
        }

        private async Task SendReminderOnceAsync(
            Guid meetingId,
            string meetingTitle,
            DateTimeOffset meetingStartsAt,
            int minutesBefore,
            TimeZoneInfo tz,
            IMeetingParticipantRepository participantRepo,
            INotificationRepository notificationRepo,
            IRealtimeNotifier realtimeNotifier,
            CancellationToken ct)
        {
            // Convert meeting time for message display (local)
            var localStart = TimeZoneInfo.ConvertTime(meetingStartsAt, tz);

            var title = $"Podsetnik: {meetingTitle}";
            var timeUntilText = minutesBefore == 60 ? "za 1 sat" : $"za {minutesBefore} minuta";
            var body = $"Sastanak počinje {timeUntilText} ({localStart:HH:mm})";

            _logger.LogInformation("Reminder candidate: meeting={MeetingId} ({Title}) {MinutesBefore}m", meetingId, meetingTitle, minutesBefore);

            var participantIds = await participantRepo.GetActiveParticipantIdsAsync(meetingId, ct);
            var createdCount = 0;

            foreach (var userId in participantIds)
            {
                var alreadySent = await notificationRepo.ExistsMeetingReminderAsync(
                    userId: userId,
                    meetingId: meetingId,
                    minutesBefore: minutesBefore,
                    title: title,
                    body: body,
                    ct: ct);

                if (alreadySent)
                    continue;

                var notification = new UserNotification
                {
                    Id = Guid.NewGuid(),
                    UserId = userId,
                    Type = NotificationType.MeetingReminder,
                    Title = title,
                    Body = body,
                    IsRead = false,
                    CreatedAt = DateTimeOffset.UtcNow,
                    MeetingId = meetingId
                };

                await notificationRepo.AddAsync(notification, ct);

                var dto = new NotificationDto(
                    notification.Id,
                    notification.Type,
                    notification.Title,
                    notification.Body,
                    notification.IsRead,
                    notification.CreatedAt,
                    notification.MeetingId,
                    null, null, null, null
                );

                await realtimeNotifier.NotifyNotificationAsync(userId, dto, ct);
                createdCount++;
            }

            if (createdCount > 0)
                await notificationRepo.SaveChangesAsync(ct);

            _logger.LogInformation("Sent {Count} reminders ({MinutesBefore}m) for meeting {MeetingId}", createdCount, minutesBefore, meetingId);
        }

        private static async Task AlignToNextTick(CancellationToken ct)
        {
            var now = DateTimeOffset.UtcNow;
            var minutes = now.Minute;
            var next = ((minutes / 5) + 1) * 5;
            var delayMinutes = (next >= 60) ? (60 - minutes) : (next - minutes);

            var target = new DateTimeOffset(
                now.Year, now.Month, now.Day,
                now.Hour, now.Minute, 0,
                TimeSpan.Zero).AddMinutes(delayMinutes);

            var delay = target - now;
            if (delay > TimeSpan.Zero && delay < TimeSpan.FromMinutes(5))
                await Task.Delay(delay, ct);
        }

        private static TimeZoneInfo ResolveBelgradeTimeZone()
        {
            try { return TimeZoneInfo.FindSystemTimeZoneById("Europe/Belgrade"); }
            catch
            {
                try { return TimeZoneInfo.FindSystemTimeZoneById("Central European Standard Time"); }
                catch { return TimeZoneInfo.Local; }
            }
        }
    }
}
