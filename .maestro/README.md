# Maestro flows

UI flows for checking Shelfly on a device or emulator with [Maestro](https://maestro.dev).

| Flow | Tag | What it checks |
|---|---|---|
| `smoke_launch.yaml` | smoke | App launches to the home screen |
| `add_item_manual.yaml` | smoke | Adding an item through the form, then seeing it in the list |
| `model_download.yaml` | ai | Downloading the on-device model until "Model ready" (~2.6 GB, several minutes) |
| `assistant_typed_request.yaml` | ai | The assistant turning a typed request into an item and adding it |

`subflows/` holds shared steps (launch and skip onboarding, open the AI settings).

## Running

```sh
maestro test .maestro                                   # smoke flows
maestro test .maestro/model_download.yaml               # one flow
maestro --device <serial> test .maestro/assistant_typed_request.yaml
```

Every flow takes `APP_ID` (default `dev.ishubhamsingh.shelfly`). To test a release build installed
next to the Play version, build it with an `applicationIdSuffix` and pass the matching ID:

```sh
maestro test -e APP_ID=dev.ishubhamsingh.shelfly.r8test .maestro/assistant_typed_request.yaml
```

Other variables: `ITEM_NAME` (add_item_manual), `REQUEST` and `EXPECTED_ITEM` (assistant_typed_request).

Defaults are written as `${APP_ID || '...'}` fallbacks rather than an `env:` block, because a
flow's `env:` values take priority over `-e` and the override would be silently ignored. On a
phone that also has the Play version, a wrong `APP_ID` drives the real app (these flows add items
and start a 2.6 GB download), so check an override first with a package that doesn't exist:

```sh
maestro test -e APP_ID=dev.does.not.exist .maestro/smoke_launch.yaml   # must fail: "not installed"
```

The `ai` flows need a device that can run the model on its GPU. On 2026-12-20 a Snapdragon
SM8735 phone worked; the emulator hasn't been confirmed.
