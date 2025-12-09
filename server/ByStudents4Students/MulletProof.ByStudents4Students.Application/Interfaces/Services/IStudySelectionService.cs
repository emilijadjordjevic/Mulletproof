namespace MulletProof.ByStudents4Students.Application.Interfaces.Services
{
    public interface IStudySelectionService
    {
        Task SelectStudyProgramAsync(Guid userId, Guid studyProgramId);
        Task SelectStudyYearAsync(Guid userId, Guid studyYearId);
    }
}