using Microsoft.AspNetCore.Mvc;
using MulletProof.ByStudents4Students.Application.Interfaces.Services;

namespace MulletProof.ByStudents4Students.API.Controllers
{
    [ApiController]
    [Route("api/relationships")]
    public class UserRelationshipsController : Controller
    {
        private readonly IUserRelationshipService _service;

        public UserRelationshipsController(IUserRelationshipService service)
        {
            _service = service;
        }

        [HttpPost("{userId}/friend/{friendId}")]
        public async Task<IActionResult> AddFriend(Guid userId, Guid friendId)
        {
            await _service.AddFriendAsync(userId, friendId);
            return Ok();
        }

        [HttpPost("{userId}/block/{targetUserId}")]
        public async Task<IActionResult> BlockUser(Guid userId, Guid targetUserId)
        {
            await _service.BlockUserAsync(userId, targetUserId);
            return Ok();
        }

        [HttpGet("{userId}/friends")]
        public async Task<IActionResult> GetFriends(Guid userId)
        {
            return Ok(await _service.GetFriendsAsync(userId));
        }

        [HttpGet("{userId}/blocked")]
        public async Task<IActionResult> GetBlockedUsers(Guid userId)
        {
            return Ok(await _service.GetBlockedUsersAsync(userId));
        }

        [HttpPost("{senderId}/friend-request/{receiverId}")]
        public async Task<IActionResult> SendRequest(Guid senderId, Guid receiverId)
        {
            await _service.SendFriendRequestAsync(senderId, receiverId);
            return Ok();
        }

        [HttpPost("{receiverId}/friend-request/{senderId}/accept")]
        public async Task<IActionResult> Accept(Guid receiverId, Guid senderId)
        {
            await _service.AcceptFriendRequestAsync(receiverId, senderId);
            return Ok();
        }

        [HttpPost("{receiverId}/friend-request/{senderId}/reject")]
        public async Task<IActionResult> Reject(Guid receiverId, Guid senderId)
        {
            await _service.RejectFriendRequestAsync(receiverId, senderId);
            return Ok();
        }

        [HttpDelete("{userId}/block/{targetUserId}")]
        public async Task<IActionResult> Unblock(Guid userId, Guid targetUserId)
        {
            await _service.UnblockUserAsync(userId, targetUserId);
            return Ok();
        }

        [HttpGet("{userId}/friend-requests")]
        public async Task<IActionResult> GetPendingFriendRequests(Guid userId)
        {
            var result = await _service.GetPendingFriendRequestsAsync(userId);
            return Ok(result);
        }

        [HttpDelete("{senderId}/friend-request/{receiverId}")]
        public async Task<IActionResult> CancelFriendRequest(Guid senderId, Guid receiverId)
        {
            await _service.CancelFriendRequestAsync(senderId, receiverId);
            return Ok();
        }
    }
}
