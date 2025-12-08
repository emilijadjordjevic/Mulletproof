using MulletProof.ByStudents4Students.Application.DTOs.University;

namespace MulletProof.ByStudents4Students.Application.Interfaces.Services
{
    public interface IFacultyUniversityService
    {
        public Task<UniversityFacultyDto> GetUniversityAndFaculty(string email);
    }
}