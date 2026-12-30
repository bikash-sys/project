# Requirements

The feature list (F01 to F05) was agreed on 2026-12-30. Details marked **Proposed** still need the project owner's approval.

## Problem

College students exploring new areas of Bengaluru struggle to find good, cheap street food, and sharing what they find takes too much effort.

**Observed**

- The project owner and friends found a good, cheap momo stall only by chance while roaming.
- Searching Google Maps mostly showed bigger restaurants. One golgappa search showed ₹600 for 10 pieces.
- The owner told hostel friends about the momo stall but did not post it on Instagram, because posting took too much effort.
- About 90% of the friends asked said they need this. The number of friends asked is not recorded.

**Assumed, not tested**

- Students will add stalls if it takes about 20 seconds, and will do it more than once.
- Fake stalls will be rare.
- Students beyond the owner's friends have the same problem.

## Functional requirements

### F01: Find nearby stalls

- As a student, I want to see stalls near me on a map so that I can find cheap street food in an unfamiliar area.
- Given stalls exist nearby, when I open the map, then I see each one as a rough area, not an exact point, because carts move.
- Failure case (**Proposed**): if location is off or refused, I can still move the map by hand. If there are no stalls nearby, the app says so and offers to add one.

### F02: Add a stall

- As a student, I want to add a stall quickly so that others can find it and I can remember it.
- Given I am at a stall, when I add a photo, price with quantity (such as ₹30 for 6) and a short review, then the stall appears on the map as Unverified.
- Failure case (**Proposed**): if the photo, price, quantity or location is missing, the app shows which one and does not add the stall. If the upload fails, my entry is kept so I can retry.

### F03: View a stall

- As a student, I want to open a stall and see its photo, price, reviews and comments so that I can decide whether to go.
- Given a stall is on the map, when I open it, then I see its photo, price with quantity, reviews, comments and whether it is verified.
- Given the price is wrong, when I add a comment, then other people who open the stall can see it.
- Failure case (**Proposed**): if the stall cannot load, the app shows an error and a retry button.

### F04: Verify a stall

- As a student, I want to know which stalls are confirmed so that I do not travel for nothing.
- Given a stall is Unverified, when 2 people other than the person who added it have added photos, then the admin can review it.
- Given the admin reviews the photos, when they decide, then the stall is marked verified, wrong, moved or occasional. The admin can remove a wrong stall.
- Given I visit and nobody is there, when I upload a photo showing that, then the admin can see it in the review.
- Failure case (**Proposed**): photos from the person who added the stall do not count towards the 2.

### F05: Keep a food diary

- As a student, I want to see the stalls I have added so that I remember what I ate and where.
- Given I have added stalls, when I open my diary, then I see them with their photo, price, review and area.
- Failure case (**Proposed**): if I have not added any, the app explains how to add the first one.

## Quality and access

- N01: Adding a stall takes about 20 seconds. **Proposed** test: time 5 students from opening the app to finishing, on their own phones and mobile data. At least 4 should finish within 20 seconds.
- Access (**Proposed**):
  - Anyone using the app can view stalls, reviews and comments.
  - Only the admin can change a stall's status or remove it.
  - Only I can see my diary as a list. The stalls in it are still public on the map.
  - Test by trying each admin action from a normal user's account and checking that it is refused.

## Scope

- Required for v1: F01 to F05.
- Deferred:
  - Home screen widget: useful for faster adding, but the main app must work first.
  - Alerts about new stalls nearby: need enough users and stalls to be useful.

## Open questions

- Does v1 cover golgappa only, or other street food too?
- What happens when someone adds a stall that is already on the map?
- Do users need to sign in? The 2-person rule and the diary both need a way to tell users apart.
- Are directions and filtering by dish part of v1? Both came up in early planning but are not in the agreed list.
- How can a vendor ask for their stall to be removed?
