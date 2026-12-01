# XO ONLINE Firestore Security Specification

## 1. Data Invariants
1. **Authenticated Access Only**: Every read and write requires `request.auth != null` (supports Google Sign-In and Anonymous Guest Auth).
2. **Owner-Isolated Profiles & Match History**:
   - `/users/{userId}` can only be read, created, or updated by `request.auth.uid == userId`. No listing or deletion is allowed, and no email/PII is stored in the document.
   - `playerCode` (fixed random player ID) and `createdAt` are immutable after profile creation.
   - `xp` increments are strictly bounded (`0 <= delta <= 50`) and synced with `totalMatches == existing().totalMatches + 1`.
   - `/users/{userId}/history/{matchId}` requires the parent `/users/{userId}` document to exist (Master Gate), is strictly owner-only, and cannot be updated or deleted once created (preventing duplicate XP farming).
3. **Strict Multi-Game Room Transitions**:
   - `gameType` (`xo`, `connect4`, `snakes`, `ludo`), `mode`, `maxPlayers` (`2`, `3`, `4`), `hostUid`, and `createdAt` are immutable after creation.
   - Joining appends exactly one unique player (`playerUids.size() <= maxPlayers`); rooms auto-transition to `playing` when `playerUids.size() == maxPlayers`.
   - Early Quick Start (`status: 'waiting' -> 'playing'`) is strictly forbidden unless `maxPlayers > 2` AND `playerUids.size() >= 2` (1-player solo Quick Start and 2-player Early Start are rejected at the rule layer).
   - Moves are strictly gated to `request.auth.uid == existing().turnUid`.
   - Rematch increments `roundSeq` by 1 and resets `winnerUid` to `''`.
   - Closed rooms are terminally locked (`existing().status != 'closed'`).

## 2. Adversarial "Dirty Dozen" Payloads (Expected: PERMISSION_DENIED)
1. Unauthenticated read or write to `/users/{uid}`, `/users/{uid}/history/{matchId}`, or `/rooms/{roomId}`.
2. Reading or writing another user's `/users/{otherUid}` profile or `/users/{otherUid}/history`.
3. Changing `playerCode` or `uid` on `/users/{uid}` update.
4. Inflating `xp` by `+500` in a single `/users/{uid}` update or changing `xp` without incrementing `totalMatches`.
5. Creating a `/users/{uid}/history/{matchId}` doc when parent `/users/{uid}` does not exist or updating an existing history entry.
6. Creating a room with `hostUid` spoofed or `status: 'playing'`.
7. Calling Quick Start on a 2-player room (`maxPlayers == 2`) or when only 1 player is inside a 3–4 player room (`playerUids.size() < 2`).
8. Joining a room that is already `playing` or `closed`, or joining twice.
9. Making a move when `request.auth.uid != existing().turnUid`.
10. Injecting a ghost field (e.g., `isAdmin: true`) into `/users` or `/rooms`.
11. Forging `createdAt` or `updatedAt` timestamps instead of `request.time`.
12. Updating a room after `status == 'closed'`.
