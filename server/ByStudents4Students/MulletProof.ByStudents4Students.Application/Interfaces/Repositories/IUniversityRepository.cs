using MulletProof.ByStudents4Students.Domain.Entities.Universities;
using System;
using System.Collections.Generic;
using System.Linq;
using System.Text;
using System.Threading.Tasks;

namespace MulletProof.ByStudents4Students.Application.Interfaces.Repositories
{
    public interface IUniversityRepository
    {
        Task<List<University>> GetAllAsync();
    }
}
