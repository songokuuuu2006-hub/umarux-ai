# UMARUX AI — Moroccan curriculum structure

This branch now contains the first structured catalogue for the school-level and pathway selector.

## Included structure

- Primary: grades 3, 4, 5 and 6 (one all-subjects option per grade).
- Middle school: grades 7, 8 and 9, each with General and International pathways.
- Common Core (Tronc Commun): Science — International, Literature & Humanities, Economics.
- First Baccalaureate: Mathematical Sciences — International, Experimental Sciences — International, Literature & Humanities.
- Second Baccalaureate: Mathematical Sciences — International, Physical Sciences — International, Life & Earth Sciences — International, Physical Sciences — General, Literature, Humanities, Economics.

## Implementation

The catalogue is defined in `app/src/main/java/com/umarux/ai/CurriculumCatalog.kt` as stable IDs plus Arabic display labels. The same IDs should be used for lesson, exercise, and correction content so that changing a selected level/pathway filters the content consistently.

## Content quality rule

This is a pathway catalogue, not a claim that the lesson library is complete. Subjects, lessons, exercises, and worked solutions should be populated progressively and checked against the current Moroccan curriculum and the relevant General/International programme before being published.
