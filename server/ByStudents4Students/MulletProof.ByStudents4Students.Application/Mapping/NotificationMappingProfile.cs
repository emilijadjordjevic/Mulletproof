using AutoMapper;
using MulletProof.ByStudents4Students.Application.DTOs.Notifications;
using MulletProof.ByStudents4Students.Domain.Entities.Notifications;

namespace MulletProof.ByStudents4Students.Application.Mapping
{
    public class NotificationMappingProfile : Profile
    {
        public NotificationMappingProfile()
        {
            CreateMap<UserNotification, NotificationDto>();

            CreateMap<NotificationDto, UserNotification>()
                .ForMember(dest => dest.UserId, opt => opt.Ignore()); // DTO doesn't contain it
        }
    }
}
