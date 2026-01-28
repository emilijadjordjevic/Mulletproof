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
        private readonly TimeSpan _checkInterval = TimeSpan.FromMinutes(5);

        public MeetingReminderService(
            IServiceProvider services,
            ILogger<MeetingReminderService> logger)
        {
            _services = services;
            _logger = logger;
        }

        protected override async Task ExecuteAsync(CancellationToken stoppingToken)
        {
            _logger.LogInformation("Meeting Reminder Service started");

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

                await Task.Delay(_checkInterval, stoppingToken);
            }

            _logger.LogInformation("Meeting Reminder Service stopped");
        }

        private async Task ProcessRemindersAsync(CancellationToken ct)
        {
            using var scope = _services.CreateScope();

            var meetingRepo = scope.ServiceProvider.GetRequiredService<IMeetingRepository>();
            var participantRepo = scope.ServiceProvider.GetRequiredService<IMeetingParticipantRepository>();
            var notificationRepo = scope.ServiceProvider.GetRequiredService<INotificationRepository>();
            var realtimeNotifier = scope.ServiceProvider.GetRequiredService<IRealtimeNotifier>();

            var now = DateTimeOffset.UtcNow;

            var reminderTime30 = now.AddMinutes(30);
            var reminderTime60 = now.AddMinutes(60);

            var upcomingMeetings = await meetingRepo.GetUpcomingMeetingsInRangeAsync(
                now.AddMinutes(25),
                now.AddMinutes(65),
                ct);

            foreach (var meeting in upcomingMeetings)
            {
                var timeUntilMeeting = meeting.StartsAt - now;

                if (timeUntilMeeting.TotalMinutes >= 25 && timeUntilMeeting.TotalMinutes <= 35)
                {
                    await SendReminderToParticipantsAsync(
                        meeting.Id,
                        meeting.Title,
                        meeting.StartsAt,
                        "za 30 minuta",
                        participantRepo,
                        notificationRepo,
                        realtimeNotifier,
                        ct);
                }

                else if (timeUntilMeeting.TotalMinutes >= 55 && timeUntilMeeting.TotalMinutes <= 65)
                {
                    await SendReminderToParticipantsAsync(
                        meeting.Id,
                        meeting.Title,
                        meeting.StartsAt,
                        "za 1 sat",
                        participantRepo,
                        notificationRepo,
                        realtimeNotifier,
                        ct);
                }
            }
        }

        private async Task SendReminderToParticipantsAsync(
            Guid meetingId,
            string meetingTitle,
            DateTimeOffset startsAt,
            string timeUntil,
            IMeetingParticipantRepository participantRepo,
            INotificationRepository notificationRepo,
            IRealtimeNotifier realtimeNotifier,
            CancellationToken ct)
        {
            _logger.LogInformation("Sending reminder for meeting {MeetingId} ({Title})", meetingId, meetingTitle);

            var participantIds = await participantRepo.GetActiveParticipantIdsAsync(meetingId, ct);

            foreach (var userId in participantIds)
            {
                var notification = new UserNotification
                {
                    Id = Guid.NewGuid(),
                    UserId = userId,
                    Type = NotificationType.MeetingReminder,
                    Title = $"Podsetnik: {meetingTitle}",
                    Body = $"Sastanak počinje {timeUntil} ({startsAt:HH:mm})",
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
            }

            await notificationRepo.SaveChangesAsync(ct);

            _logger.LogInformation("Sent reminders to {Count} participants", participantIds.Count);
        }
    }
}