using System.Collections.Concurrent;

namespace MulletProof.ByStudents4Students.Common.Registry
{
    public class ConnectionRegistry : IConnectionRegistry
    {
        private readonly ConcurrentDictionary<Guid, ConcurrentDictionary<string, byte>> _map = new();
        public void Add(Guid userId, string connectionId)
        {
            var set = _map.GetOrAdd(userId, _ => new ConcurrentDictionary<string, byte>());
            set.TryAdd(connectionId, 0);
        }

        public IEnumerable<string> GetConnections(Guid userId)
        {
            if (_map.TryGetValue(userId, out var set))
                return set.Keys.ToList();

            return Array.Empty<string>();
        }

        public bool IsOnline(Guid userId)
        {
            return _map.ContainsKey(userId);
        }

        public void Remove(Guid userId, string connectionId)
        {
            if (_map.TryGetValue(userId, out var set))
            {
                set.TryRemove(connectionId, out _);
                if (set.IsEmpty) _map.TryRemove(userId, out _);
            }
        }
    }
}