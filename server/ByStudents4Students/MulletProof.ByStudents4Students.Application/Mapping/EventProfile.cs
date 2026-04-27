using AutoMapper;
using MulletProof.ByStudents4Students.Application.DTOs.Auth;
using MulletProof.ByStudents4Students.Application.DTOs.Event;
using MulletProof.ByStudents4Students.Application.DTOs.Other;
using MulletProof.ByStudents4Students.Domain.Entities.Category;
using MulletProof.ByStudents4Students.Domain.Entities.Event;
using MulletProof.ByStudents4Students.Domain.Entities.Users;

namespace MulletProof.ByStudents4Students.Application.Mapping
{
    public class EventProfile : Profile
    {
        public EventProfile()
        {
            CreateMap<Event, EventDetailsDto>()
            .ForMember(dest => dest.Options,
               opt => opt.MapFrom(src =>
                   src.EventOptions.Select(eo => new OptionDto
                   {
                       Id = eo.Option.Id,
                       Name = eo.Option.Name,
                       ImageUrl = eo.Option.ImageUrl
                   }).ToList()))
            .ForMember(dest => dest.AttendeeCount,
                opt => opt.MapFrom(src => src.UserEvents.Count))
            .ForMember(dest => dest.Attendees,
                opt => opt.MapFrom(src => src.UserEvents.Select(ue => ue.User)))
            .ForMember(dest => dest.ImageUrl,
                opt => opt.MapFrom(src => src.ImageUrl))
            .ForMember(dest => dest.Organizer,
                opt => opt.MapFrom(src => src.CreatedByUser));

            

            CreateMap<Option, OptionDto>();
            CreateMap<User, AtendeeDto>();
        }
    }
}
