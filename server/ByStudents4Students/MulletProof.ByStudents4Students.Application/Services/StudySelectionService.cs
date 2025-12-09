using MulletProof.ByStudents4Students.Application.Interfaces.Repositories;
using MulletProof.ByStudents4Students.Application.Interfaces.Services;
using MulletProof.ByStudents4Students.Common.Exceptions;

namespace MulletProof.ByStudents4Students.Application.Services
{
    public class StudySelectionService : IStudySelectionService
    {
        private readonly IUserRepository _userRepo;
        private readonly IStudyProgramRepository _studyProgramRepository;
        private readonly IStudyYearRepository _studyYearRepository;

        public StudySelectionService(IUserRepository userRepo, IStudyProgramRepository studyProgramRepository, IStudyYearRepository studyYearRepository)
        {
            _userRepo = userRepo;
            _studyProgramRepository = studyProgramRepository;
            _studyYearRepository = studyYearRepository;
        }

        public async Task SelectStudyProgramAsync(Guid userId, Guid studyProgramId)
        {
            var user = await _userRepo.GetByIdAsync(userId)
                       ?? throw new NotFoundException("User not found.");

            var program = await _studyProgramRepository.GetByIdAsync(studyProgramId)
                          ?? throw new NotFoundException("Study program not found.");

            user.StudyProgramId = program.Id;
            user.FacultyId = program.FacultyId;

            await _userRepo.UpdateAsync(user);
        }

        public async Task SelectStudyYearAsync(Guid userId, Guid studyYearId)
        {
            var user = await _userRepo.GetByIdAsync(userId)
                       ?? throw new NotFoundException("User not found.");

            var year = await _studyYearRepository.GetByIdAsync(studyYearId)
                       ?? throw new NotFoundException("Study year not found.");

            user.StudyYearId = year.Id;
            user.StudyProgramId = year.StudyProgramId;

            await _userRepo.UpdateAsync(user);
        }
    }
}