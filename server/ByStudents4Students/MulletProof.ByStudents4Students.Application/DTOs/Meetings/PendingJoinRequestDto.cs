namespace MulletProof.ByStudents4Students.Application.DTOs.Meetings
{
    public sealed record PendingJoinRequestDto(
        Guid RequestId,
        Guid RequesterUserId,
        string? Message,
        DateTimeOffset CreatedAt
    );
}