using MulletProof.ByStudents4Students.Application.DTOs.Search;
using MulletProof.ByStudents4Students.Application.DTOs.University;

namespace MulletProof.ByStudents4Students.Application.Interfaces.Services
{
    public interface IFacultyUniversityService
    {
        public Task<UniversityFacultyDto> GetUniversityAndFaculty(string email);
        Task<List<StudyProgramDto>> GetStudyProgramsForFacultyAsync(Guid facultyId);
        Task<List<StudyYearDto>> GetStudyYearsForProgramAsync(Guid studyProgramId);

        Task<List<SearchOptionDto>> GetAllUniversitiesAsync();
        Task<List<SearchOptionDto>> GetFacultiesByUniversityIdAsync(Guid universityId);
        Task<IEnumerable<SearchOptionDto>> GetAllFacultiesAsync();
    }
}