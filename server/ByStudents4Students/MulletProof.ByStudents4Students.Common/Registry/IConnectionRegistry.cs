namespace MulletProof.ByStudents4Students.Common.Registry
{
    public interface IConnectionRegistry
    {
        void Add(Guid userId, string connectionId);
        void Remove(Guid userId, string connectionId);
        IEnumerable<string> GetConnections(Guid userId);
        bool IsOnline(Guid userId);
    }
}