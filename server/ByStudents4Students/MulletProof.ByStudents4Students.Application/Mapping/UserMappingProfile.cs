using AutoMapper;
using MulletProof.ByStudents4Students.Application.DTOs.User;
using MulletProof.ByStudents4Students.Application.DTOs.Auth;
using MulletProof.ByStudents4Students.Domain.Entities.Users;

namespace MulletProof.ByStudents4Students.Application.Mapping
{
    public class UserMappingProfile : Profile
    {
        public UserMappingProfile() 
        {
            CreateMap<UserOptionsDto, UserOption>();
                        
            CreateMap<User, UserDto>()
                .ReverseMap();

            CreateMap<User, UserProfileDto>()
                .ForMember(d => d.UniversityName, o => o.MapFrom(s => s.University != null ? s.University.Name : null))
                .ForMember(d => d.FacultyName, o => o.MapFrom(s => s.Faculty != null ? s.Faculty.Name : null))
                .ForMember(d => d.StudyProgramName, o => o.MapFrom(s => s.StudyProgram != null ? s.StudyProgram.Name : null))
                .ForMember(d => d.StudyYearCode, o => o.MapFrom(s => s.StudyYear != null ? s.StudyYear.Code : null))
                .ForMember(d => d.Status, o => o.MapFrom(s => s.Status.ToString()));
        }
    }
}
