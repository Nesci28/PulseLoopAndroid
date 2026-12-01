# B11: why sleep is missing

The Da Rings B11 bracelet never answers the CRP sleep query. This page records the evidence.

## The symptom

PulseLoop asks for sleep with group 2, command 14 (`2/14 [day]`). The Colmi R11 answers it on
firmware `MOY-R1K3-2.1.6` (issue #29). The B11 runs firmware `MOY-I3W3-1.2.4`.

Between 2026-11-29 and 2026-12-01, PulseLoop sent `2/14` to the B11 92 times. The B11 answered none
of them. It answered every other group-2 history query in the same passes:

- HR, HRV, SpO2 and stress timelines (`2/15`, `2/16`, `2/17`, `2/47`)
- temperature (`2/22`) and stored steps (`2/18`)

The B11 was worn at night. Its HR history covers 00:20 to 07:10. So it is not a wear problem.

## The probes

Version 96 added read-only probes, sent once per connection to the B11 only. The B11 answered on
2026-12-01:

| Probe | Request | Reply | Meaning |
|---|---|---|---|
| `querySupportSpO2Type` | `2/37` | `01` | Sleep-time SpO2: the firmware tracks sleep. |
| `querySleepState` | `2/48` | `00 00` | The B11 understands the query. |
| `querySupportGomore` | `7/0` | `01 01` | The B11 supports GoMore. |
| Sleep, `[day, frameIndex]` | `2/14 [0, 0]`, `2/14 [1, 0]` | none | The payload shape is not the cause. |

## Working theory

The `MOY-I3W3` firmware computes sleep with GoMore, a licensed algorithm. In the vendor app, group 7
reads the bracelet's GoMore identity (`7/2`) and sends it a key (`7/3`). Without a key, the
bracelet likely never stages a night, so `2/14` has nothing to return.

This theory is not proven yet. Two checks would settle it:

1. Read the saved key with `querySavedGomoreKey` (`7/1`), a read-only query.
2. Pair the B11 once with the official Da Rings app, then capture its Bluetooth traffic
   (HCI snoop log) while it syncs a night. Do not accept a firmware update.

PulseLoop must not fetch or forge a GoMore key. If the bracelet needs one, the official app provides
it.
