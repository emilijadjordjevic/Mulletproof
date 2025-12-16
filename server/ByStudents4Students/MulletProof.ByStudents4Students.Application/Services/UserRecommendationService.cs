using AutoMapper;
using MulletProof.ByStudents4Students.Application.DTOs.User;
using MulletProof.ByStudents4Students.Application.Interfaces.Repositories;
using MulletProof.ByStudents4Students.Application.Interfaces.Services;
using System;
using System.Collections.Generic;
using System.Linq;
using System.Text;
using System.Threading.Tasks;

namespace MulletProof.ByStudents4Students.Application.Services
{
    public class UserRecommendationService : IUserRecommendationService
    {
        private readonly IUserRelationshipRepository _relationshipRepository;

        public UserRecommendationService(IUserRelationshipRepository relationshipRepository)
        {
            _relationshipRepository = relationshipRepository;
        }

        public async Task<IEnumerable<RecommendedUserDto>> RecommendUsersAsync(Guid userId, int limit = 10)
        {
            var users = await _relationshipRepository.GetUsersWithDetailsAsync();
            var currentUser = users.First(u => u.Id == userId);

            var currentOptions = currentUser.UserOptions
                .Select(uo => uo.OptionId)
                .ToHashSet();

            var recommendations = new List<RecommendedUserDto>();

            var excludedUserIds = await _relationshipRepository.GetExcludedUserIdsAsync(userId);

            foreach (var user in users)
            {
                if (user.Id == userId)
                    continue;

                if (excludedUserIds.Contains(user.Id))
                    continue;

                int score = 0;

                if (user.UniversityId == currentUser.UniversityId)
                    score += 20;

                if (user.FacultyId == currentUser.FacultyId)
                    score += 30;

                if (user.StudyProgramId == currentUser.StudyProgramId)
                    score += 25;

                if (user.StudyYearId == currentUser.StudyYearId)
                    score += 15;

                if (!string.IsNullOrEmpty(user.City) &&
                    user.City == currentUser.City)
                    score += 10;

                var sharedOptions = user.UserOptions
                    .Count(uo => currentOptions.Contains(uo.OptionId));

                score += sharedOptions * 5;

                if (score > 0)
                {
                    recommendations.Add(new RecommendedUserDto
                    {
                        UserId = user.Id,
                        Username = user.Username,
                        ProfileImageUrl = user.ProfileImageUrl,
                        Score = score
                    });
                }
            }

            return recommendations
                .OrderByDescending(r => r.Score)
                .Take(limit)
                .ToList();
        }
    }
}
