using AutoMapper;
using MulletProof.ByStudents4Students.Application.DTOs.Other;
using MulletProof.ByStudents4Students.Domain.Entities.Category;

namespace MulletProof.ByStudents4Students.Application.Mapping
{
    public class CategoryMappingProfile : Profile
    {
        public CategoryMappingProfile()
        {
            CreateMap<Option, OptionDto>();

            //CreateMap<Category, CategoryDto>()
            //    .ForMember(dest => dest.Options, opt => opt.MapFrom(src => src.Options.Select(o => new OptionDto { Name = o.Name, ImageUrl = o.ImageUrl })));
            CreateMap<Category, CategoryDto>();
        }
    }
}