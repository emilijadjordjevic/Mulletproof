using Microsoft.EntityFrameworkCore;
using MulletProof.ByStudents4Students.Domain.Entities;
using MulletProof.ByStudents4Students.Domain.Entities.Category;
using MulletProof.ByStudents4Students.Domain.Entities.Event;
using MulletProof.ByStudents4Students.Domain.Entities.Chats;
using MulletProof.ByStudents4Students.Domain.Entities.Universities;
using MulletProof.ByStudents4Students.Domain.Entities.Users;
using MulletProof.ByStudents4Students.Domain.Entities.Meetings;
using MulletProof.ByStudents4Students.Domain.Entities.Notifications;

namespace MulletProof.ByStudents4Students.Infrastructure.Data.Context
{
    public class ApplicationDbContext : DbContext
    {
        public ApplicationDbContext(DbContextOptions<ApplicationDbContext> options)
            : base(options)
        {
        }
        public DbSet<User> Users { get; set; } = null!;
        public DbSet<Category> Categories { get; set; } = null!;
        public DbSet<Option> Options { get; set; } = null!;
        public DbSet<UserOption> UserOptions { get; set; } = null!;
        public DbSet<Faculty> Faculties { get; set; } = null!;
        public DbSet<StudyProgram> StudyPrograms { get; set; } = null!;
        public DbSet<StudyYear> StudyYears { get; set; } = null!;
        public DbSet<EmailVerificationToken> EmailVerificationTokens { get; set; }
        public DbSet<UserRelationship> UserRelationships { get; set; }
        public DbSet<Event> Events { get; set; }
        public DbSet<EventOption> EventOptions { get; set; }
        public DbSet<UserEvent> UserEvents { get; set; }
        public DbSet<Chat> Chats { get; set; } = null!;
        public DbSet<ChatInvite> ChatInvites { get; set; } = null!;
        public DbSet<ChatMember> ChatMembers { get; set; } = null!;
        public DbSet<ChatMessage> ChatMessages { get; set; } = null!;
        public DbSet<Meeting> Meetings { get; set; } = null!;
        public DbSet<MeetingParticipant> MeetingParticipants { get; set; } = null!;
        public DbSet<MeetingUserReview> MeetingUserReviews { get; set; } = null!;
        public DbSet<UserNotification> Notifications { get; set; } = null!;
        public DbSet<MeetingJoinRequest> MeetingJoinRequests { get; set; } = null!;
        public DbSet<MeetingInvitation> MeetingInvitations{ get; set; } = null!;
        public DbSet<University> Universities { get; set; } = null!;
        public DbSet<UserFcmToken> FcmTokens { get; set; } = null!;

        public DbSet<UserReport> UserReports { get; set; } = null!;
        public DbSet<PasswordResetToken> PasswordResetTokens { get; set; } = null!;

        protected override void OnModelCreating(ModelBuilder modelBuilder)
        {
            base.OnModelCreating(modelBuilder);

            modelBuilder.ApplyConfigurationsFromAssembly(typeof(ApplicationDbContext).Assembly);

            modelBuilder.Entity<User>(entity =>
            {
                entity.HasOne(u => u.University)
                      .WithMany()
                      .HasForeignKey(u => u.UniversityId);

                entity.HasOne(u => u.Faculty)
                      .WithMany()
                      .HasForeignKey(u => u.FacultyId);

                entity.HasOne(u => u.StudyProgram)
                      .WithMany()
                      .HasForeignKey(u => u.StudyProgramId);

                entity.HasOne(u => u.StudyYear)
                      .WithMany()
                      .HasForeignKey(u => u.StudyYearId);
            });
        }
    }
}