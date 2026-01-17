using MulletProof.ByStudents4Students.Application.DTOs.Notifications;
using System;
using System.Collections.Generic;
using System.Linq;
using System.Text;
using System.Threading.Tasks;

namespace MulletProof.ByStudents4Students.Application.Interfaces.Services.Notifications
{
    public interface IFcmPushNotificationsService
    {
        Task SendNotificationAsync(Guid userId, NotificationDto notification, CancellationToken ct = default);
    }
}
