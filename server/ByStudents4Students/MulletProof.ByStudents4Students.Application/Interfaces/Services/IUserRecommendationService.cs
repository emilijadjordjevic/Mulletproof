using MulletProof.ByStudents4Students.Application.DTOs.User;
using System;
using System.Collections.Generic;
using System.Linq;
using System.Text;
using System.Threading.Tasks;

namespace MulletProof.ByStudents4Students.Application.Interfaces.Services
{
    public interface IUserRecommendationService
    {
        Task<IEnumerable<RecommendedUserDto>> RecommendUsersAsync(Guid userId, int limit = 10);
        Task<IEnumerable<UserProfileDto>> RecommendUserProfilesAsync(Guid userId, int limit = 10);
    }
}
