using Microsoft.EntityFrameworkCore;
using MulletProof.ByStudents4Students.Application.Interfaces.Repositories.Chats;
using MulletProof.ByStudents4Students.Domain.Entities.Chats;
using MulletProof.ByStudents4Students.Infrastructure.Data.Context;
using System;

namespace MulletProof.ByStudents4Students.Infrastructure.Data.Repositories.Chats
{
    public class ChatMemberRepository : IChatMemberRepository
    {
        private readonly ApplicationDbContext _db;
        public ChatMemberRepository(ApplicationDbContext db) => _db = db;
        public async Task AddAsync(ChatMember member, CancellationToken ct)
        {
            await _db.ChatMembers.AddAsync(member, ct);
        }

        public async Task<ChatMember?> GetAsync(Guid chatId, Guid userId, CancellationToken ct)
        {
            return await _db.ChatMembers.FirstOrDefaultAsync(x => x.ChatId == chatId && x.UserId == userId, ct);
        }

        public async Task<List<ChatMember>> GetMembersAsync(Guid chatId, CancellationToken ct)
        {
            return await _db.ChatMembers.Where(x => x.ChatId == chatId).ToListAsync(ct); 
        }

        public async Task SaveChangesAsync(CancellationToken ct)
        {
            await _db.SaveChangesAsync(ct);
        }

        public async Task UpdateAsync(ChatMember member, CancellationToken ct = default)
        {
            _db.ChatMembers.Update(member);
            await _db.SaveChangesAsync(ct);
        }
    }
}
