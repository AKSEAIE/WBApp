package com.example.tbd.controllers;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.tbd.ResponseDTOS.PageResponse;
import com.example.tbd.utilities.PageRequests;
import com.example.tbd.RequestDTOS.Message.SendMessageRequest;
import com.example.tbd.ResponseDTOS.Message.CandidacyResponse;
import com.example.tbd.ResponseDTOS.Message.ConversationSummaryResponse;
import com.example.tbd.ResponseDTOS.Message.MessageResponse;
import com.example.tbd.services.ConversationService;

@RestController
@RequestMapping("/conversations")
public class MessageRestController {

    private ConversationService conversationService;

    @Autowired
    public MessageRestController(ConversationService conversationService){
        this.conversationService = conversationService;
    }

    @GetMapping("")
    public ResponseEntity<PageResponse<ConversationSummaryResponse>> getMyConversations(@AuthenticationPrincipal Long userId,
            @RequestParam(required=false) Integer page, @RequestParam(required=false) Integer size){
        HttpHeaders header = new HttpHeaders();
        header.add("Conversations For: ", userId.toString());
        return new ResponseEntity<PageResponse<ConversationSummaryResponse>>(
                this.conversationService.findConversationsByParticipant(userId, PageRequests.of(page, size)), header, HttpStatus.ACCEPTED);
    }

    /** What the listing page needs to show a "Message the seller" control, or hide it. */
    @GetMapping("/listing/{listingId}/candidacy")
    public ResponseEntity<CandidacyResponse> getMyCandidacy(@PathVariable Long listingId,
            @AuthenticationPrincipal Long userId){
        HttpHeaders header = new HttpHeaders();
        header.add("Requested Listing: ", listingId.toString());
        return new ResponseEntity<CandidacyResponse>(
                this.conversationService.findCandidacy(listingId, userId), header, HttpStatus.ACCEPTED);
    }

    @GetMapping("/{conversationId}/messages")
    public ResponseEntity<PageResponse<MessageResponse>> getMessages(@PathVariable Long conversationId,
            @AuthenticationPrincipal Long userId,
            @RequestParam(required=false) Integer page, @RequestParam(required=false) Integer size){
        HttpHeaders header = new HttpHeaders();
        header.add("Conversation: ", conversationId.toString());
        return new ResponseEntity<PageResponse<MessageResponse>>(
                this.conversationService.findMessages(conversationId, userId, PageRequests.of(page, size)), header, HttpStatus.ACCEPTED);
    }

    /** Opens the thread on first use, which is why this hangs off the candidate rather than a conversation id. */
    @PostMapping("/candidate/{candidateId}/messages")
    public ResponseEntity<MessageResponse> sendMessage(@PathVariable Long candidateId,
            @RequestBody SendMessageRequest newMessage, @AuthenticationPrincipal Long userId){
        HttpHeaders header = new HttpHeaders();
        header.add("Candidate: ", candidateId.toString());
        return new ResponseEntity<MessageResponse>(
                this.conversationService.sendMessage(candidateId, userId, newMessage), header, HttpStatus.ACCEPTED);
    }

    @PatchMapping("/{conversationId}/read")
    public ResponseEntity<String> markRead(@PathVariable Long conversationId, @AuthenticationPrincipal Long userId){
        HttpHeaders header = new HttpHeaders();
        header.add("Conversation: ", conversationId.toString());
        this.conversationService.markRead(conversationId, userId);
        return new ResponseEntity<String>("Marked as read", header, HttpStatus.ACCEPTED);
    }
}
