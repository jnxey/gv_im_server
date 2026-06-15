package com.gvchat.im.domain.service;

import com.gvchat.im.common.constant.WsEvents;
import com.gvchat.im.common.dto.HandleFriendRequestDto;
import com.gvchat.im.common.dto.SendFriendRequestDto;
import com.gvchat.im.common.dto.UpdateFriendDto;
import com.gvchat.im.common.enums.FriendRequestStatus;
import com.gvchat.im.common.enums.FriendStatus;
import com.gvchat.im.common.exception.ApiException;
import com.gvchat.im.common.port.ImNotificationPort;
import com.gvchat.im.domain.entity.Friend;
import com.gvchat.im.domain.entity.FriendRequest;
import com.gvchat.im.domain.repository.FriendRepository;
import com.gvchat.im.domain.repository.FriendRequestRepository;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class FriendService {
    private final FriendRepository friendRepository;
    private final FriendRequestRepository friendRequestRepository;
    @org.springframework.beans.factory.annotation.Autowired(required = false)
    private com.gvchat.im.common.port.ImNotificationPort notificationPort;

public FriendRequest sendRequest(Long fromUserId, SendFriendRequestDto dto) {
        Long to = dto.getToUserId();
        if (fromUserId.equals(to)) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Cannot add self");
        }
        if (areFriends(fromUserId, to)) {
            throw new ApiException(HttpStatus.CONFLICT, "Already friends");
        }
        if (friendRequestRepository.existsByFromUserIdAndToUserIdAndStatus(fromUserId, to, FriendRequestStatus.PENDING)) {
            throw new ApiException(HttpStatus.CONFLICT, "Request pending");
        }
        FriendRequest request = FriendRequest.builder()
                .fromUserId(fromUserId)
                .toUserId(to)
                .message(dto.getMessage() != null ? dto.getMessage() : "")
                .status(FriendRequestStatus.PENDING)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();
        FriendRequest saved = friendRequestRepository.save(request);
        notifyFriendRequest(to, fromUserId, saved.getMessage());
        return saved;
    }

    public FriendRequest handleRequest(Long userId, Long requestId, HandleFriendRequestDto dto) {
        FriendRequest request = friendRequestRepository.findById(requestId)
                .filter(r -> r.getToUserId().equals(userId))
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Request not found"));
        if (request.getStatus() != FriendRequestStatus.PENDING) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Request already handled");
        }
        FriendRequestStatus newStatus = FriendRequestStatus.fromValue(dto.getAction());
        request.setStatus(newStatus);
        request.setUpdatedAt(LocalDateTime.now());
        friendRequestRepository.save(request);
        if (newStatus == FriendRequestStatus.ACCEPTED) {
            createFriendship(request.getFromUserId(), request.getToUserId());
            notifyFriendAccept(request.getFromUserId(), request.getToUserId());
        }
        return request;
    }

    public List<FriendRequest> getPendingRequests(Long userId) {
        return friendRequestRepository.findByToUserIdAndStatusOrderByCreatedAtDesc(userId, FriendRequestStatus.PENDING);
    }

    public List<Friend> getFriendList(Long userId) {
        return friendRepository.findByUserIdAndStatusOrderByGroupNameAscRemarkAsc(userId, FriendStatus.NORMAL);
    }

    public List<Friend> getBlockedList(Long userId) {
        return friendRepository.findByUserIdAndStatusOrderByGroupNameAscRemarkAsc(userId, FriendStatus.BLOCKED);
    }

    public List<String> getFriendGroups(Long userId) {
        return friendRepository.findDistinctGroupNames(userId);
    }

    public Friend updateFriend(Long userId, Long friendId, UpdateFriendDto dto) {
        Friend friend = requireFriendEdge(userId, friendId);
        if (dto.getRemark() != null) friend.setRemark(dto.getRemark());
        if (dto.getGroupName() != null) friend.setGroupName(dto.getGroupName());
        return friendRepository.save(friend);
    }

    public Friend blockFriend(Long userId, Long friendId) {
        Friend friend = requireFriendEdge(userId, friendId);
        friend.setStatus(FriendStatus.BLOCKED);
        return friendRepository.save(friend);
    }

    public Friend unblockFriend(Long userId, Long friendId) {
        Friend friend = friendRepository.findByUserIdAndFriendId(userId, friendId)
                .filter(f -> f.getStatus() == FriendStatus.BLOCKED)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Blocked friend not found"));
        friend.setStatus(FriendStatus.NORMAL);
        return friendRepository.save(friend);
    }

    public void deleteFriend(Long userId, Long friendId) {
        friendRepository.findByUserIdAndFriendId(userId, friendId).ifPresent(friendRepository::delete);
        friendRepository.findByUserIdAndFriendId(friendId, userId).ifPresent(friendRepository::delete);
    }

    public boolean areFriends(Long userA, Long userB) {
        return friendRepository.findByUserIdAndFriendId(userA, userB)
                .filter(f -> f.getStatus() == FriendStatus.NORMAL)
                .isPresent();
    }

    private void createFriendship(Long userA, Long userB) {
        LocalDateTime now = LocalDateTime.now();
        friendRepository.save(Friend.builder().userId(userA).friendId(userB).remark("").groupName("").status(FriendStatus.NORMAL).createdAt(now).build());
        friendRepository.save(Friend.builder().userId(userB).friendId(userA).remark("").groupName("").status(FriendStatus.NORMAL).createdAt(now).build());
    }

    private Friend requireFriendEdge(Long userId, Long friendId) {
        return friendRepository.findByUserIdAndFriendId(userId, friendId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Friend not found"));
    }

    private void notifyFriendRequest(Long toUserId, Long fromUserId, String message) {
        if (notificationPort == null) return;
        Map<String, Object> data = new HashMap<>();
        data.put("from_user_id", fromUserId);
        data.put("message", message);
        notificationPort.sendToUser(toUserId, WsEvents.FRIEND_REQUEST_NOTIFY, data);
    }

    private void notifyFriendAccept(Long fromUserId, Long toUserId) {
        if (notificationPort == null) return;
        Map<String, Object> data = new HashMap<>();
        data.put("friend_id", toUserId);
        notificationPort.sendToUser(fromUserId, WsEvents.FRIEND_ACCEPT_NOTIFY, data);
    }
}
