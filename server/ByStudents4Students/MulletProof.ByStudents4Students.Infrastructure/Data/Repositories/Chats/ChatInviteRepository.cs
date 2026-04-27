using Microsoft.EntityFrameworkCore;
using MulletProof.ByStudents4Students.Application.Interfaces.Repositories.Chats;
using MulletProof.ByStudents4Students.Domain.Entities.Chats;
using MulletProof.ByStudents4Students.Domain.Entities.Chats.Enum;
using MulletProof.ByStudents4Students.Infrastructure.Data.Context;
using System;

namespace MulletProof.ByStudents4Students.Infrastructure.Data.Repositories.Chats
{
    public class ChatInviteRepository : IChatInviteRepository
    {
        private readonly ApplicationDbContext _db;
        public ChatInviteRepository(ApplicationDbContext db) => _db = db;

        public async Task AddAsync(ChatInvite invite, CancellationToken ct = default)
        {
            await _db.ChatInvites.AddAsync(invite, ct);
        }

        public async Task<ChatInvite?> GetByIdAsync(Guid inviteId, CancellationToken ct = default)
        {
            return await _db.ChatInvites.FirstOrDefaultAsync(x => x.Id == inviteId, ct);
        }

        public async Task<ChatInvite?> GetPendingInviteAsync(Guid chatId, Guid invitedUserId, CancellationToken ct = default)
        {
            return await _db.ChatInvites.FirstOrDefaultAsync(x =>
                        x.ChatId == chatId &&
                        x.InvitedUserId == invitedUserId &&
                        x.Status == ChatInviteStatus.Pending, ct);
        }

        public async Task SaveChangesAsync(CancellationToken ct = default)
        {
            await _db.SaveChangesAsync(ct);
        }
    }
}