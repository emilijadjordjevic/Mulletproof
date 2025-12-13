namespace MulletProof.ByStudents4Students.Application.DTOs.Other
{
    public class CategoryDto
    {
        public int Id { get; set; }
        public string Name { get; set; } = null!;
        public ICollection<OptionDto> Options { get; set; } = null!;
    }
}