using AutoMapper;
using MulletProof.ByStudents4Students.Application.DTOs.University;
using MulletProof.ByStudents4Students.Application.Interfaces.Repositories;
using MulletProof.ByStudents4Students.Application.Interfaces.Services;

namespace MulletProof.ByStudents4Students.Application.Services
{
    public class UniversityFacultyService : IFacultyUniversityService
    {
        IFacultyRepository _repo;
        IMapper _mapper;

        public UniversityFacultyService(IFacultyRepository repo, IMapper mapper)
        {
            _repo = repo;
            _mapper = mapper;
        }
        public async Task<UniversityFacultyDto> GetUniversityAndFaculty(string email)
        {

            var domain = email.Split('@').Last().Trim().ToLowerInvariant();

            var faculty = await _repo.GetByDomainAsync(domain);
            var dto = _mapper.Map<UniversityFacultyDto>(faculty);

            return dto;
        }
    }
}