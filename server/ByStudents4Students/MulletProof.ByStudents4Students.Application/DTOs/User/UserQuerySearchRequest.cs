namespace MulletProof.ByStudents4Students.Application.DTOs.User
{
    public record UserQuerySearchRequest(string Query, int Limit = 20);
}
