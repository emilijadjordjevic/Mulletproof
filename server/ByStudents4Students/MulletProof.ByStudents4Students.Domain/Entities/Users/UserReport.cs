using System;
using System.Collections.Generic;
using System.Linq;
namespace MulletProof.ByStudents4Students.Domain.Entities.Users
{
    public class UserReport
    {
        public Guid Id { get; set; } = Guid.NewGuid();

        public Guid ReporterUserId { get; set; }
        public User ReporterUser { get; set; } = null!;

        public Guid ReportedUserId { get; set; }
        public User ReportedUser { get; set; } = null!;

        public UserReportReason Reason { get; set; }
        public string? Description { get; set; }

        public DateTime CreatedAt { get; set; } = DateTime.UtcNow;
    }
}
