using AutoMapper;
using MulletProof.ByStudents4Students.Application.DTOs.Event;
using MulletProof.ByStudents4Students.Application.DTOs.Other;
using MulletProof.ByStudents4Students.Domain.Entities.Category;
using MulletProof.ByStudents4Students.Domain.Entities.Event;

namespace MulletProof.ByStudents4Students.Application.Mapping
{
    public class EventProfile : Profile
    {
        public EventProfile()
        {
            CreateMap<Event, EventDetailsDto>()
                .ForMember(dest => dest.Options,
                    opt => opt.MapFrom(src =>
                        src.EventOptions.Select(eo => eo.Option)))
                .ForMember(dest => dest.AttendeeCount,
                    opt => opt.MapFrom(src => src.UserEvents.Count))
                .ForMember(dest => dest.ImageUrl,
                    opt => opt.MapFrom(src => src.ImageUrl));

            CreateMap<Option, OptionDto>();
        }
    }
}
