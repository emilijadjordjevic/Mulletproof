using Microsoft.EntityFrameworkCore;
using MulletProof.ByStudents4Students.Application.Interfaces.Repositories;
using MulletProof.ByStudents4Students.Domain.Entities.Universities;
using MulletProof.ByStudents4Students.Infrastructure.Data.Context;
using System;
using System.Collections.Generic;
using System.Linq;
using System.Text;
using System.Threading.Tasks;

namespace MulletProof.ByStudents4Students.Infrastructure.Data.Repositories
{
    public class UniversityRepository : IUniversityRepository
    {
        private readonly ApplicationDbContext _context; // Tvoj DbContext
        public UniversityRepository(ApplicationDbContext context) => _context = context;

        public async Task<List<University>> GetAllAsync()
        {
            return await _context.Universities.ToListAsync();
        }
    }
}
