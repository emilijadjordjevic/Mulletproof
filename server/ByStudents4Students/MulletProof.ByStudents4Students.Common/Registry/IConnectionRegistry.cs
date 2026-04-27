namespace MulletProof.ByStudents4Students.Common.Registry
{
    public interface IConnectionRegistry
    {
        bool Add(Guid userId, string connectionId);
        public bool Remove(Guid userId, string connectionId, out IReadOnlyCollection<Guid> lastChats);
        IEnumerable<string> GetConnections(Guid userId);
        bool IsOnline(Guid userId);
        void JoinChat(Guid userId, string connectionId, Guid chatId);
        void LeaveChat(Guid userId, string connectionId, Guid chatId);
    }
}