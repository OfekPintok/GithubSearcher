# Cache Strategy Challenge

This document describes the **problem space**, not a prescribed solution.

Your task is to improve how the app decides **when cached data should be used** versus **when fresh data should be fetched from the network**.

---

## Current Situation

The app stores GitHub repository data locally to:
- Improve performance
- Support offline usage

Each cached item includes metadata indicating **when it was last updated**.  
However, this information is not currently used in any meaningful way.

As a result, cached data may:
- Be reused long after it becomes outdated
- Prevent necessary network refreshes
- Lead to unclear or inconsistent behavior

---

## Goal

Design and implement a cache invalidation strategy that answers the question:

> “Is this cached data still good enough to use right now?”

Your solution should balance:
- Correctness
- User experience
- Simplicity

---

## Things to Consider

While designing your approach, think about:

- How old is “too old” for cached data?
- Should users ever see stale data?
- What happens when the network is unavailable?
- How should explicit refresh actions behave?
- Should different types of data age differently?

There are multiple valid answers. Be prepared to explain yours.

---

## Constraints

- Cached entities already store a timestamp indicating when they were saved
- The repository layer is responsible for deciding between cache and network
- The existing architecture should remain intact

---

## Validation

Your implementation should be verifiable through unit tests.  
Tests should clearly demonstrate how the cache behaves under different conditions, such as:

- Recently cached data
- Clearly outdated data
- Explicit refresh requests
- Network failures

The exact scenarios and assertions are up to you.

---

## Notes

This exercise is intentionally underspecified.

We are less interested in *what exact rules you choose* and more interested in:
- How you reason about the problem
- How clearly you encode those rules in code
- How well your tests describe the intended behavior

---

## Questions to Reflect On

- Would you ever return stale data on purpose?
- How would your approach scale if more data types were added?
- What tradeoffs did you make, and why?

Good luck!
