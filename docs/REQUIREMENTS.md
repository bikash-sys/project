# Requirements

F01 to F05 were agreed on 2026-12-30. Search by dish, stall circles, sign-in rules and F06 were agreed on 2026-12-31. Details marked **Proposed** still need the project owner's approval.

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
- Given stalls exist nearby, when I open the map, then I see each one as a circle about 100 m across, not an exact pin, because carts move.
- Given stalls sell different foods, when I search for or choose a dish such as momos, then I see only the stalls that sell it. Otherwise I see all street food.
- Failure case (**Proposed**): if location is off or refused, I can still move the map by hand. If no stalls match nearby, the app says so and offers to add one.

### F02: Add a stall

- As a student, I want to add a stall quickly so that others can find it and I can remember it.
- Given I am signed in and at a stall, when I add a photo, food type, price with quantity (such as ₹30 for 6) and a short review, then the stall appears on the map as an Unverified circle.
- Given a stall with the same food type already has a circle where I am, when I post, then the app shows that stall's photo and asks "Is it this one?" Yes adds my review to it, with no second circle. No creates a new stall.
- Given only stalls with other food types are there, when I post, then a new stall is created without asking.
- **Proposed**: the circle is shifted slightly so that its centre does not give away the exact spot.
- Given I am not signed in, when I try to add a stall, then the app asks me to sign in first.
- Failure case (**Proposed**): if the photo, food type, price, quantity or location is missing, the app shows which one and does not add the stall. If the upload fails, my entry is kept so I can retry.

### F03: View a stall

- As a student, I want to open a stall and see its photo, price, reviews and comments so that I can decide whether to go.
- Given a stall is on the map, when I open it, then I see its photo, price with quantity, reviews, comments and whether it is verified.
- Given the price is wrong, when I add a comment, then other people who open the stall can see it.
- Failure case (**Proposed**): if the stall cannot load, the app shows an error and a retry button.

### F04: Verify a stall

- As a student, I want to know which stalls are confirmed so that I do not travel for nothing.
- Given a stall is Unverified, when 2 people other than the person who added it have added photos, then the admin can review it. **Proposed**: photos posted with a review of the same stall count.
- Given the admin reviews the photos, when they decide, then the stall is marked verified, wrong, moved or occasional. The admin can remove a wrong stall.
- Given I visit and nobody is there, when I upload a photo showing that, then the admin can see it in the review.
- Failure case (**Proposed**): photos from the person who added the stall do not count towards the 2.

### F05: Keep a food diary

- As a student, I want to see the stalls I have added so that I remember what I ate and where.
- Given I have added stalls, when I open my diary, then I see them with their photo, price, review and area.
- Failure case (**Proposed**): if I have not added any, the app explains how to add the first one.

### F06: Request removal

- As a vendor, I want to ask for my stall to be removed so that I am not listed against my wishes.
- Given I have signed in with a normal account, when I request removal of a stall, then the admin receives the request. There is no special vendor account.
- Given the admin has checked the request, when they approve it, then the stall is removed from the map.
- Failure case (**Proposed**): if the admin rejects the request, the stall stays and the person who asked can see the result.

## Quality and access

- N01: Adding a stall takes about 20 seconds. **Proposed** test: time 5 students from opening the app to finishing, on their own phones and mobile data. At least 4 should finish within 20 seconds.
- Access (**Proposed**):
  - Agreed: anyone can view and search stalls without signing in. Adding a stall or requesting removal needs an account.
  - Reviews, comments, photos and the diary also need an account.
  - Only the admin can change a stall's status or remove it.
  - Only I can see my diary as a list. The stalls in it are still public on the map.
  - Test by trying each admin action from a normal user's account and checking that it is refused.

## Scope

- Required for v1: F01 to F06.
- Deferred:
  - Directions: the project owner decided to leave them out of v1.
  - Home screen widget: useful for faster adding, but the main app must work first.
  - Alerts about new stalls nearby: need enough users and stalls to be useful.

## Existing apps

Found in a web search on 2026-12-31. None has been installed or tried yet.

- [Street Saathi](https://nasvinet.org/street-saathi-mobile-app/): lists street food sellers in Indian cities. This looks closest to Thela.
- [Mera Thela](https://smartnet.niua.org/smartcode/solutions/mera-thela.html): a government-backed project connecting customers with street vendors, planned as a pilot in Pune.
- [Thela App](https://apps.apple.com/us/app/thela-app/id6448839797): an iPhone app for ordering from street vendors, mainly fresh produce.

## Open questions

- What does Thela do better than Street Saathi? Try it in one area of Bengaluru to find out.
