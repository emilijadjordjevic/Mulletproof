namespace MulletProof.ByStudents4Students.Application.DTOs.Other
{
    public class CategoryDto
    {
        public string Name { get; set; } = null!;
        public ICollection<OptionDto> Options { get; set; } = null!;
    }
}