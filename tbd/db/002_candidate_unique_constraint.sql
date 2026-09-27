-- OPTIONAL, AND IT CAN FAIL ON EXISTING DATA. Read before running.
--
-- Candidate declared a unique constraint on ("candidate_listing", "initiator") — the field
-- names, not the column names. Those columns do not exist, so the constraint was never
-- created and `candidates` could not be built from the entities at all. The entity now names
-- the real columns (listing_id, initiator_id).
--
-- The existing database already has a candidates table, so nothing breaks without this file.
-- Applying it adds the guard the entity always intended: one person may queue once per listing.
--
-- It will fail if duplicates already exist, which is likely: the duplicate check in
-- CandidateService queries findCandidateByListingIdAndUserId, whose JPQL filters on
-- c.candidateListing.listingsUser.userId — the listing's OWNER rather than the initiator — so
-- it never matched a real buyer and never blocked a second candidacy.

-- 1. Look before you leap.
SELECT listing_id, initiator_id, COUNT(*) AS duplicates
FROM candidates
GROUP BY listing_id, initiator_id
HAVING COUNT(*) > 1;

-- 2. Only if the query above returns no rows:
-- ALTER TABLE candidates
--     ADD CONSTRAINT uk_candidates_listing_initiator UNIQUE (listing_id, initiator_id);
