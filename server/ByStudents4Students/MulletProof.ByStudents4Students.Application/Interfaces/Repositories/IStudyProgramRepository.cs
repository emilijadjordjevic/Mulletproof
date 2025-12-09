using MulletProof.ByStudents4Students.Domain.Entities.University;

namespace MulletProof.ByStudents4Students.Application.Interfaces.Repositories
{
    public interface IStudyProgramRepository
    {
        Task<List<StudyProgram>> GetByFacultyIdAsync(Guid facultyId);
        Task<StudyProgram?> GetByIdAsync(Guid id);
    }
}