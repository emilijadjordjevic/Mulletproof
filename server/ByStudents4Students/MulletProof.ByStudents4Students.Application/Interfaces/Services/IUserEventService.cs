namespace MulletProof.ByStudents4Students.Application.Interfaces.Services
{
    public interface IUserEventService
    {
        Task AttendAsync(Guid eventId, Guid userId);
        Task LeaveAsync(Guid eventId, Guid userId);
    }
}
