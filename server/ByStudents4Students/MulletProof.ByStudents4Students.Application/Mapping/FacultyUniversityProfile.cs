using AutoMapper;
using MulletProof.ByStudents4Students.Application.DTOs.University;
using MulletProof.ByStudents4Students.Domain.Entities.University;

namespace MulletProof.ByStudents4Students.Application.Mapping
{
    public class FacultyUniversityProfile : Profile
    {
        public FacultyUniversityProfile() 
        {
            CreateMap<Faculty, UniversityFacultyDto>()
                .ForMember(dest => dest.FacultyId, opt => opt.MapFrom(src => src.Id))
                .ForMember(dest => dest.FacultyName, opt => opt.MapFrom(src => src.Name))
                .ForMember(dest => dest.UniversityId, opt => opt.MapFrom(src => src.UniversityId))
                .ForMember(dest => dest.UniversityName, opt => opt.MapFrom(src => src.University.Name))
                .ReverseMap();
        }
    }
}