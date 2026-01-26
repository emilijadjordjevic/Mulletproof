using AutoMapper;
using MulletProof.ByStudents4Students.Application.DTOs.User;
using MulletProof.ByStudents4Students.Application.Interfaces.Repositories;
using MulletProof.ByStudents4Students.Application.Interfaces.Services;
using MulletProof.ByStudents4Students.Domain.Entities.Users;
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


    public async Task<IEnumerable<UserProfileDto>> RecommendUserProfilesAsync(Guid userId, int limit = 10)
    {
        var users = await _relationshipRepository.GetUsersWithDetailsAsync();
        var currentUser = users.First(u => u.Id == userId);

        var currentOptions = currentUser.UserOptions
            .Select(uo => uo.OptionId)
            .ToHashSet();

        var excludedUserIds = await _relationshipRepository.GetExcludedUserIdsAsync(userId);

        var scored = new List<(User user, int score)>();

        foreach (var user in users)
        {
            if (user.Id == userId) continue;
            if (excludedUserIds.Contains(user.Id)) continue;

            int score = 0;

            if (user.UniversityId == currentUser.UniversityId) score += 20;
            if (user.FacultyId == currentUser.FacultyId) score += 30;
            if (user.StudyProgramId == currentUser.StudyProgramId) score += 25;
            if (user.StudyYearId == currentUser.StudyYearId) score += 15;

            if (!string.IsNullOrWhiteSpace(user.City) &&
                user.City == currentUser.City)
            {
                score += 10;
            }

            var sharedOptions = user.UserOptions.Count(uo => currentOptions.Contains(uo.OptionId));
            score += sharedOptions * 5;

            if (score > 0)
                scored.Add((user, score));
        }

        var topUsers = scored
            .OrderByDescending(x => x.score)
            .Take(limit)
            .Select(x => x.user)
            .ToList();

        return topUsers.Select(u => new UserProfileDto
        {
            Id = u.Id,
            FirstName = u.FirstName,
            LastName = u.LastName,
            ProfileImageUrl = u.ProfileImageUrl,
            Gender = u.Gender,
            City = u.City,

            UniversityId = u.UniversityId,
            UniversityName = u.University?.Name,

            FacultyId = u.FacultyId,
            FacultyName = u.Faculty?.Name,

            StudyProgramId = u.StudyProgramId,
            StudyProgramName = u.StudyProgram?.Name,

            StudyYearId = u.StudyYearId,
            StudyYearCode = u.StudyYear?.Code,

            Status = u.Status
        }).ToList();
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
