package com.example.tbd.services;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.example.tbd.ResponseDTOS.PageResponse;
import com.example.tbd.RequestDTOS.Message.SendMessageRequest;
import com.example.tbd.ResponseDTOS.Message.CandidacyResponse;
import com.example.tbd.ResponseDTOS.Message.ConversationSummaryResponse;
import com.example.tbd.ResponseDTOS.Message.MessageResponse;
import com.example.tbd.enums.CandidateStatus;
import com.example.tbd.models.Candidate;
import com.example.tbd.models.Conversation;
import com.example.tbd.models.Message;
import com.example.tbd.models.PostObject;
import com.example.tbd.models.User;
import com.example.tbd.repositories.ConversationDAO;
import com.example.tbd.repositories.MessageDAO;

import jakarta.transaction.Transactional;

@Transactional
@Service
public class ConversationService {

    private ConversationDAO conversationDAO;
    private MessageDAO messageDAO;
    private CandidateService candidateService;
    private UserService userService;

    @Autowired
    public ConversationService(ConversationDAO conversationDAO, MessageDAO messageDAO,
            CandidateService candidateService, UserService userService){
        this.conversationDAO = conversationDAO;
        this.messageDAO = messageDAO;
        this.candidateService = candidateService;
        this.userService = userService;
    }

    /**
     * Sends a message on a candidate, opening the thread if this is the first one. The reason is
     * required only for that opening message.
     */
    public MessageResponse sendMessage(Long candidateId, Long senderId, SendMessageRequest request){
        if(request == null || request.getText() == null || request.getText().isBlank()){
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "A message needs some text");
        }

        Candidate candidate = this.candidateService.findByCandidateId(candidateId);
        assertCanSend(candidate, senderId);

        LocalDateTime now = LocalDateTime.now();
        Conversation conversation = this.conversationDAO.findByCandidateId(candidateId).orElse(null);

        if(conversation == null){
            if(request.getReason() == null || request.getReason().isBlank()){
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Pick a reason before opening a thread");
            }
            conversation = new Conversation();
            conversation.setCandidate(candidate);
            conversation.setReason(request.getReason().trim());
            conversation.setDateCreated(now);
            conversation.setLastMessageAt(now);
            conversation = this.conversationDAO.save(conversation);
        }

        Message message = new Message();
        message.setConversation(conversation);
        message.setSender(this.userService.findByUserId(senderId));
        message.setText(request.getText().trim());
        message.setTimeStamp(now);
        Message saved = this.messageDAO.save(message);

        conversation.setLastMessageAt(now);
        markReadFor(conversation, senderId, now);// sending counts as having read your own thread
        this.conversationDAO.save(conversation);

        return toResponse(saved);
    }

    /**
     * Where the caller stands on one listing. 404s when they hold no candidacy there, which is the
     * normal answer for a browsing stranger, so the listing page treats it as "nothing to open".
     */
    public CandidacyResponse findCandidacy(Long listingId, Long userId){
        Candidate candidate = this.candidateService.findByListingAndInitiator(listingId, userId);
        Long conversationId = this.conversationDAO.findByCandidateId(candidate.getCandidateId())
                .map(Conversation::getConversationId)
                .orElse(null);

        return new CandidacyResponse(candidate.getCandidateId(), conversationId,
                candidate.getStatus(), canSend(candidate));
    }

    public PageResponse<ConversationSummaryResponse> findConversationsByParticipant(Long userId, Pageable pageable){
        return PageResponse.of(this.conversationDAO.findByParticipant(userId, pageable),
                conversations -> summarise(conversations, userId));
    }

    private List<ConversationSummaryResponse> summarise(List<Conversation> conversations, Long userId){
        List<ConversationSummaryResponse> summaries = new ArrayList<>();

        for(Conversation conversation : conversations){
            Candidate candidate = conversation.getCandidate();
            User counterpart = counterpartOf(candidate, userId);

            summaries.add(new ConversationSummaryResponse(
                    conversation.getConversationId(),
                    candidate.getCandidateId(),
                    candidate.getCandidateListing().getListingId(),
                    candidate.getCandidateListing().getObject().getName(),
                    counterpart.getFirstName() + " " + counterpart.getLastName(),
                    conversation.getReason(),
                    conversation.getLastMessageAt(),
                    isUnreadFor(conversation, userId),
                    canSend(candidate)));
        }
        return summaries;
    }

    /**
     * Reading a thread marks it read for whoever opened it. The DAO returns newest first so that
     * page 0 is the bottom of the thread; the slice is flipped back here so a page always reads
     * oldest to newest, which is the order a conversation is rendered in.
     */
    public PageResponse<MessageResponse> findMessages(Long conversationId, Long userId, Pageable pageable){
        Conversation conversation = findByConversationId(conversationId);
        assertParticipant(conversation.getCandidate(), userId);

        PageResponse<MessageResponse> messages = PageResponse.of(
                this.messageDAO.findByConversationId(conversationId, pageable),
                newestFirst -> {
                    List<MessageResponse> oldestFirst = new ArrayList<>();
                    for(int i = newestFirst.size() - 1; i >= 0; i--){
                        oldestFirst.add(toResponse(newestFirst.get(i)));
                    }
                    return oldestFirst;
                });

        markReadFor(conversation, userId, LocalDateTime.now());
        this.conversationDAO.save(conversation);

        return messages;
    }

    public void markRead(Long conversationId, Long userId){
        Conversation conversation = findByConversationId(conversationId);
        assertParticipant(conversation.getCandidate(), userId);
        markReadFor(conversation, userId, LocalDateTime.now());
        this.conversationDAO.save(conversation);
    }

    private Conversation findByConversationId(Long conversationId){
        return this.conversationDAO.findByConversationId(conversationId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Conversation doesn't exist"));
    }

    private void assertParticipant(Candidate candidate, Long userId){
        boolean participant = candidate.getInitiator().getUserId().equals(userId)
                || candidate.getOwner().getUserId().equals(userId);
        if(!participant){
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Not part of this conversation");
        }
    }

    /**
     * Acceptance opens messaging regardless of the listing's setting; before that it is open only
     * if the seller allowed it. A dismissed candidate keeps its thread but can no longer post to it.
     */
    private void assertCanSend(Candidate candidate, Long senderId){
        assertParticipant(candidate, senderId);

        if(candidate.getStatus() == CandidateStatus.DISMISSED){
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                    "This candidate was dismissed, so the thread is read-only");
        }
        if(candidate.getStatus() == CandidateStatus.ACCEPTED){
            return;
        }
        if(candidate.getCandidateListing().getObject() instanceof PostObject postObject
                && postObject.isMessagingAllowed()){
            return;
        }
        throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                "Messaging isn't open on this listing until the owner accepts");
    }

    private boolean canSend(Candidate candidate){
        if(candidate.getStatus() == CandidateStatus.DISMISSED){
            return false;
        }
        if(candidate.getStatus() == CandidateStatus.ACCEPTED){
            return true;
        }
        return candidate.getCandidateListing().getObject() instanceof PostObject postObject
                && postObject.isMessagingAllowed();
    }

    /** The other person on the candidate — the one whose name the inbox row should carry. */
    private User counterpartOf(Candidate candidate, Long userId){
        return candidate.getInitiator().getUserId().equals(userId)
                ? candidate.getOwner()
                : candidate.getInitiator();
    }

    private void markReadFor(Conversation conversation, Long userId, LocalDateTime readAt){
        Candidate candidate = conversation.getCandidate();
        if(candidate.getInitiator().getUserId().equals(userId)){
            conversation.setInitiatorLastReadAt(readAt);
        }
        else if(candidate.getOwner().getUserId().equals(userId)){
            conversation.setOwnerLastReadAt(readAt);
        }
    }

    private boolean isUnreadFor(Conversation conversation, Long userId){
        Candidate candidate = conversation.getCandidate();
        LocalDateTime lastRead = candidate.getInitiator().getUserId().equals(userId)
                ? conversation.getInitiatorLastReadAt()
                : conversation.getOwnerLastReadAt();

        return lastRead == null || lastRead.isBefore(conversation.getLastMessageAt());
    }

    private MessageResponse toResponse(Message message){
        return new MessageResponse(
                message.getMessageId(),
                message.getSender().getUserId(),
                message.getSender().getFirstName(),
                message.getText(),
                message.getTimeStamp());
    }
}
