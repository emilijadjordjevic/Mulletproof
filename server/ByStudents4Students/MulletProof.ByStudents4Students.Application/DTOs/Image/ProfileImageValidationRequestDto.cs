namespace MulletProof.ByStudents4Students.Application.DTOs.Image
{
    public sealed class ProfileImageValidationRequestDto
    {
        public byte[] ImageBytes { get; set; } = default!;
        public string ContentType { get; set; } = default!;
    }
}
