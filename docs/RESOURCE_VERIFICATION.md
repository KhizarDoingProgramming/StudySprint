# StudySprint 4.0 — Resource Verification

**Verification date:** 2027-01-01  
**Catalogue source:** `app/src/main/java/com/example/studysprint/data/ResourceCatalogue.java`  
**Database seed:** DB version 3, `teachers` and `educational_resources`

## What shipped

The starter catalogue contains:

- **81 learning resources**
  - 43 CS, 36 BBA and 2 for both degrees
  - 23 playlists, 18 channels, 29 courses and 11 websites
- **22 teacher/channel directory entries**
  - 9 CS, 12 BBA and 1 for both degrees
- **22 Gate Smashers resources**
  - Official channel, official website, free learning library and
    19 verified subject playlists

Resource subjects use the exact names in `CurriculumCatalogue` wherever a
single primary subject applies. Broad resources with no honest single
subject use an empty subject and remain discoverable through search, degree,
provider and type filters.

## Verification method

Each included URL was checked on 2027-01-01 against a search result naming
the claimed channel, playlist, course or website, or by fetching the
provider page and matching its title, description or contents.

Rules applied:

1. Playlist IDs, channel IDs and course slugs were copied from verified
   sources. They were not constructed from a guessed naming pattern.
2. A channel link was used instead of inventing a subject playlist where
   only the channel could be verified.
3. Tracking query parameters returned by search tooling were removed only
   where the destination path remained unchanged.
4. Provider, teacher, type, degree, subject, topic, difficulty and language
   were recorded separately.
5. Cost labels describe the actual offer: free learning, free sample,
   optional paid extras, paid certificate, paid certification exam, paid
   membership and mixed free/paid catalogues are not collapsed into a
   misleading generic "free" claim.
6. Certificate and credit caveats are included in descriptions where they
   matter, including OpenLearn participation statements, Alison paid
   certificates, NPTEL proctored exams, MIT OCW's lack of credit and
   provider-run availability.

## Deliberately excluded or downgraded

Fewer verified resources were preferred to a larger catalogue containing
guesses. In this pass:

- AWS Skill Builder was excluded because the research verified the domain
  and free/paid structure, but not an exact HTTPS course URL suitable for
  seeding.
- Jenny's Lectures and CodeWithHarry subject playlist IDs were not seeded
  because only their channels and official websites were verified cleanly.
- Neso Academy playlists other than the verified data-structures
  video-in-playlist URL were not seeded.
- Farhat Lectures and Two Teachers are linked through their verified
  websites because exact official YouTube channel URLs were not returned
  cleanly.
- The paid Mindtools membership page was omitted. Its free-to-watch YouTube
  channel is included with a paid-membership caveat.
- Google Digital Garage was not seeded as a current course. The verified
  Google Skillshop digital-marketing catalogue route is used instead, with
  its badge/award described accurately.
- The Grow with Google link is the verified APAC/`ALL_in` variant; a
  Pakistan-specific variant was not verified and was not invented.

## App behaviour

- The Learn hub's **Video Learning** entry includes playlists, individual
  videos and channels.
- The **Gate Smashers** entry filters by the exact provider name
  `Gate Smashers`.
- **Free Courses** filters stored resources whose type is `Course` and
  provides local, self-reported progress states.
- YouTube playlists and videos use the official IFrame embed, with an
  external YouTube fallback. The app contains no YouTube API key and does
  not scrape, download, or promise offline/background playback.
- Broken-link reporting marks the local resource availability as
  `Reported broken`. Without a backend, that report does not leave the
  device; it is a local quality-control signal and a future sync seam.

## Refresh process

Before changing the catalogue:

1. Re-check the destination, not just a search snippet, where the provider
   page can be fetched.
2. Confirm the provider and teacher attribution still match the page.
3. Recheck free/paid, certificate, credit, account and enrolment-run terms.
4. Keep the stable catalogue key unchanged when only metadata changes, so
   bookmarks, history and course progress continue to point at the same
   seeded row on fresh installs and future catalogue refreshes.
5. Update `ResourceCatalogue.VERIFIED_AT`, this document, README counts and
   `ResourceCatalogueTest` together.
6. Run the catalogue integrity tests. They enforce unique keys, HTTPS URLs,
   known degree/type/cost values, curriculum subject spelling, Gate
   Smashers completeness and non-empty video/course filters.

Availability can change after verification. The stored verification date is
therefore part of the product data, not a permanent guarantee.
