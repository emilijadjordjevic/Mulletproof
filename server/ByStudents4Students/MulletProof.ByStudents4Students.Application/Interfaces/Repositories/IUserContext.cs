namespace MulletProof.ByStudents4Students.Application.Interfaces.Repositories
{
    public interface IUserContext
    {
        Guid UserId { get; }
        string? FullName { get; }
    }
}