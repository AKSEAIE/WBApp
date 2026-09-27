package com.example.tbd.ResponseDTOS.Message;

import com.example.tbd.enums.CandidateStatus;

/**
 * Where the caller stands on one listing, from messaging's point of view: the candidacy they hold,
 * the thread it already carries (null until someone writes the first message), and whether they may
 * write right now. The listing page needs this to decide between "Start a thread" and "Open thread".
 */
public class CandidacyResponse {

    private Long candidateId;
    private Long conversationId;
    private CandidateStatus status;
    private boolean canSend;

    public CandidacyResponse(Long candidateId, Long conversationId, CandidateStatus status, boolean canSend){
        this.candidateId = candidateId;
        this.conversationId = conversationId;
        this.status = status;
        this.canSend = canSend;
    }

    public Long getCandidateId(){ return candidateId; }
    public Long getConversationId(){ return conversationId; }
    public CandidateStatus getStatus(){ return status; }
    public boolean isCanSend(){ return canSend; }
}
