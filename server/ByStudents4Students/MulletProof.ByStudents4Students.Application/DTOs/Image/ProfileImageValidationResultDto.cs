using MulletProof.ByStudents4Students.Domain.Entities.Image;

namespace MulletProof.ByStudents4Students.Application.DTOs.Image
{
    public sealed class ProfileImageValidationResultDto
    {
        public bool IsValid { get; set; }
        public IReadOnlyCollection<ProfileImageRejectionReason> RejectionReasons { get; set; } = [];
        public double BlurScore { get; set; }
        public int FacesDetected { get; set; }
    }   
}
