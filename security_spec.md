# XO ONLINE Firestore Security Specification

## 1. Data Invariants
1. **Authenticated Access Only**: Every read and write on `/rooms/{roomId}` requires `request.auth != null` (supports both Google Sign-In and Anonymous Guest Sign-In as explicitly requested).
2. **Valid Room Identifiers**: `roomId` must match `^[a-zA-Z0-9_-]+$` with length `3..32`.
3. **Immutable Host & Creation Timestamp**: `hostUid`, `mode`, and `createdAt` can never change after creation; `createdAt` and `updatedAt` must equal `request.time`.
4. **Strict Turn & Join Transitions**:
   - Joining is only allowed when `status == 'waiting'`, `guestUid == ''`, and `request.auth.uid != hostUid`.
   - Playing moves is only allowed when `status == 'playing'`, `winner == ''`, and `request.auth.uid == turn`.
   - Rematch is only allowed when `status == 'playing'`, `winner != ''`, and caller is `hostUid` or `guestUid`.
   - Closing is only allowed when `status != 'closed'` and caller is `hostUid` or `guestUid`.
5. **Terminal State Locking**: Once `status == 'closed'`, no further updates are permitted.
6. **Bounded Board Array**: `board` must always be a 9-element list containing only `""`, `"X"`, or `"O"`.

## 2. Adversarial "Dirty Dozen" Payloads (Expected: PERMISSION_DENIED)
1. Unauthenticated read/write to `/rooms/100001`.
2. Creating a room with `hostUid` spoofed to another user's UID.
3. Creating a room with `status: 'playing'` or `guestUid` pre-filled.
4. Creating a room with a client-forged `createdAt` timestamp instead of `request.time`.
5. Creating a room with a shadow/ghost field (`isAdmin: true` or `rating: 9999`).
6. Creating a room with an oversized `roomId` (e.g. 200 chars) or invalid characters.
7. Joining a room that is already `playing` or `closed`, or joining your own waiting room.
8. Making a move when `request.auth.uid != existing().turn`.
9. Modifying `hostUid` or `guestUid` during a move update.
10. Sending a `board` list with 10 elements or invalid values like `"HACK"`.
11. Updating a room after `status == 'closed'`.
12. Listing private rooms belonging to other users (`mode == 'private'`).
