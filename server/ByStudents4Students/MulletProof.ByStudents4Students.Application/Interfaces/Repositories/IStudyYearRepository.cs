using MulletProof.ByStudents4Students.Domain.Entities.Universities;

namespace MulletProof.ByStudents4Students.Application.Interfaces.Repositories
{
    public interface IStudyYearRepository
    {
        Task<StudyYear?> GetByIdAsync(Guid id);
        Task<List<StudyYear>> GetByStudyProgramIdAsync(Guid studyProgramId);
        Task<List<StudyYear>> GetAllAsync();
    }
}