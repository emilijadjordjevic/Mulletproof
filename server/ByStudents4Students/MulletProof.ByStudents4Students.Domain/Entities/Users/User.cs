using MulletProof.ByStudents4Students.Domain.Entities.Event;
using MulletProof.ByStudents4Students.Domain.Entities.Universities;
using MulletProof.ByStudents4Students.Domain.Entities.Users.Enum;

namespace MulletProof.ByStudents4Students.Domain.Entities.Users
{
        public class User
        {
                public Guid Id { get; set; } = Guid.NewGuid();

                public string? FirstName { get; set; }
                public string? LastName { get; set; }

                public string Email { get; set; } = null!;
                public string? Username { get; set; }
                public string? PasswordHash { get; set; } = null;
                public DateTime CreatedAt { get; set; } = DateTime.UtcNow;
                public string? ProfileImageUrl { get; set; }
                public bool EmailConfirmed { get; set; } = false;
                public Gender? Gender { get; set; }
                public string? City { get; set; }


                public Guid? UniversityId { get; set; }
                public University? University { get; set; }
                public Guid? FacultyId { get; set; }
                public Faculty? Faculty { get; set; }
                public Guid? StudyProgramId { get; set; }
                public StudyProgram? StudyProgram { get; set; }
                public Guid? StudyYearId { get; set; }
                public StudyYear? StudyYear { get; set; }

                public ICollection<UserOption> UserOptions { get; set; } = new List<UserOption>();

                public ICollection<UserRelationship> RelationshipsInitiated { get; set; } = new List<UserRelationship>();
                public ICollection<UserRelationship> RelationshipsReceived { get; set; } = new List<UserRelationship>();

                public UserStatus Status { get; set; }
                public DateTime? StatusUpdatedAt { get; set; }

                public double? Latitude { get; set; }
                public double? Longitude { get; set; }
                public double? LocationAccuracyMeters { get; set; }
                public UserLocationSource? LocationSource { get; set; }
                public DateTimeOffset? LocationUpdatedAt { get; set; }

                public bool IsLocationVisible { get; set; } = false;
                public ICollection<UserEvent> UserEvents { get; set; } = new List<UserEvent>();
                public UserPresenceStatus PresenceStatus { get; set; } = UserPresenceStatus.Offline;
                public DateTimeOffset? LastSeenAt { get; set; }
                public DateTimeOffset? PresenceUpdatedAt { get; set; }
        }
}