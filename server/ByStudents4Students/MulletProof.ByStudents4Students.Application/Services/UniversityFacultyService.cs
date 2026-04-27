using AutoMapper;
using MulletProof.ByStudents4Students.Application.DTOs.Search;
using MulletProof.ByStudents4Students.Application.DTOs.University;
using MulletProof.ByStudents4Students.Application.Interfaces.Repositories;
using MulletProof.ByStudents4Students.Application.Interfaces.Services;
using MulletProof.ByStudents4Students.Common.Exceptions;

namespace MulletProof.ByStudents4Students.Application.Services
{
    public class UniversityFacultyService : IFacultyUniversityService
    {
        IFacultyRepository _repo;
        IStudyProgramRepository _studyProgramRepository;
        IStudyYearRepository _studyYearRepository;
        IUniversityRepository _universityRepository;
        IFacultyRepository _facultyRepository;  
        IMapper _mapper;

        public UniversityFacultyService(IFacultyRepository repo, IMapper mapper, IStudyProgramRepository studyProgramRepository, IStudyYearRepository studyYearRepository, IUniversityRepository universityRepository, IFacultyRepository facultyRepository)
        {
            _repo = repo;
            _mapper = mapper;
            _studyProgramRepository = studyProgramRepository;
            _studyYearRepository = studyYearRepository;
            _universityRepository = universityRepository;
            _facultyRepository = facultyRepository;
        }

        public async Task<List<StudyProgramDto>> GetStudyProgramsForFacultyAsync(Guid facultyId)
        {
            var faculty = await _repo.GetByIdAsync(facultyId);

            if (faculty == null)
                throw new NotFoundException("Faculty not found.");

            var programs = await _studyProgramRepository.GetByFacultyIdAsync(facultyId);
            return _mapper.Map<List<StudyProgramDto>>(programs);
        }

        public async Task<List<StudyYearDto>> GetStudyYearsForProgramAsync(Guid studyProgramId)
        {
            var program = await _studyProgramRepository.GetByIdAsync(studyProgramId);
            if (program == null)
                throw new NotFoundException("Study program not found.");

            var years = await _studyYearRepository.GetByStudyProgramIdAsync(studyProgramId);
            return _mapper.Map<List<StudyYearDto>>(years);
        }

        public async Task<UniversityFacultyDto> GetUniversityAndFaculty(string email)
        {
            var domain = email.Split('@').Last().Trim().ToLowerInvariant();

            var faculty = await _repo.GetByDomainAsync(domain);
            var dto = _mapper.Map<UniversityFacultyDto>(faculty);

            return dto;
        }

        public async Task<List<SearchOptionDto>> GetAllUniversitiesAsync()
        {
            var universities = await _universityRepository.GetAllAsync();
            return _mapper.Map<List<SearchOptionDto>>(universities);
        }

        
        public async Task<List<SearchOptionDto>> GetFacultiesByUniversityIdAsync(Guid universityId)
        {
            var faculties = await _repo.GetByUniversityIdAsync(universityId);
            return _mapper.Map<List<SearchOptionDto>>(faculties);
        }

        public async Task<IEnumerable<SearchOptionDto>> GetAllFacultiesAsync()
        {
            var faculties = await _facultyRepository.GetAllAsync(); 
            return faculties.Select(f => new SearchOptionDto
            {
                Id = f.Id.ToString(),
                Name = f.Name
            });
        }

    }
}