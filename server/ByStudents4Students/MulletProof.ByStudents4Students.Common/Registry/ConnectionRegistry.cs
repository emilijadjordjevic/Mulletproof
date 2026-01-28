using System.Collections.Concurrent;

namespace MulletProof.ByStudents4Students.Common.Registry
{
    public class ConnectionRegistry : IConnectionRegistry
    {
        private sealed class ConnState
        {
            public ConcurrentDictionary<Guid, byte> Chats { get; } = new();
        }

        private readonly ConcurrentDictionary<Guid, ConcurrentDictionary<string, ConnState>> _map = new();

        public bool Add(Guid userId, string connectionId)
        {
            var conns = _map.GetOrAdd(userId, _ => new ConcurrentDictionary<string, ConnState>());
            conns.TryAdd(connectionId, new ConnState());

            return conns.Count == 1;
        }

        public bool Remove(Guid userId, string connectionId, out IReadOnlyCollection<Guid> lastChats)
        {
            lastChats = Array.Empty<Guid>();

            if (!_map.TryGetValue(userId, out var conns))
                return true;

            if (conns.TryRemove(connectionId, out var state))
                lastChats = state.Chats.Keys.ToList();

            if (!conns.IsEmpty)
                return false;

            _map.TryRemove(userId, out _);
            return true;
        }

        public IEnumerable<string> GetConnections(Guid userId)
        {
            if (_map.TryGetValue(userId, out var conns))
                return conns.Keys.ToList();
            return Array.Empty<string>();
        }

        public bool IsOnline(Guid userId) => _map.ContainsKey(userId);

        public void JoinChat(Guid userId, string connectionId, Guid chatId)
        {
            if (_map.TryGetValue(userId, out var conns) &&
                conns.TryGetValue(connectionId, out var state))
            {
                state.Chats.TryAdd(chatId, 0);
            }
        }

        public void LeaveChat(Guid userId, string connectionId, Guid chatId)
        {
            if (_map.TryGetValue(userId, out var conns) &&
                conns.TryGetValue(connectionId, out var state))
            {
                state.Chats.TryRemove(chatId, out _);
            }
        }
    }
}