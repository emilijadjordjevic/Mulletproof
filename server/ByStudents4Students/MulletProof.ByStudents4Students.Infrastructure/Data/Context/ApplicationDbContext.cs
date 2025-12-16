using Microsoft.EntityFrameworkCore;
using MulletProof.ByStudents4Students.Domain.Entities;
using MulletProof.ByStudents4Students.Domain.Entities.Category;
using MulletProof.ByStudents4Students.Domain.Entities.University;
using MulletProof.ByStudents4Students.Domain.Entities.User;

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

        protected override void OnModelCreating(ModelBuilder modelBuilder)
        {
            base.OnModelCreating(modelBuilder);

            modelBuilder.ApplyConfigurationsFromAssembly(typeof(ApplicationDbContext).Assembly);
        }
    }
}