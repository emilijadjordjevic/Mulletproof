using AutoMapper;
using MulletProof.ByStudents4Students.Application.Interfaces.Repositories;
using MulletProof.ByStudents4Students.Application.Interfaces.Services;
using MulletProof.ByStudents4Students.Domain.Entities.Event;

namespace MulletProof.ByStudents4Students.Application.Services
{
    internal class UserEventService : IUserEventService
    {
        private readonly IUserEventRepository _userEventRepository;

        public UserEventService(IUserEventRepository userEventRepository)
        {
            _userEventRepository = userEventRepository;
        }

        public async Task AttendAsync(Guid eventId, Guid userId)
        {
            if (await _userEventRepository.ExistsAsync(userId, eventId))
                throw new Exception("User already attending.");

            var userEvent = new UserEvent
            {
                UserId = userId,
                EventId = eventId
            };

            await _userEventRepository.AddAsync(userEvent);
        }

        public async Task LeaveAsync(Guid eventId, Guid userId)
        {
            var userEvent = new UserEvent
            {
                UserId = userId,
                EventId = eventId
            };

            await _userEventRepository.RemoveAsync(userEvent);
        }

    }
}
