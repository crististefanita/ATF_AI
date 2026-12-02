# Core runtime packages

## Overview

These packages belong to [atf-core](../../../../README.md).
They own shared configuration/support and the neutral reporting contract,
console steps and session delegation.

## Entry points

- [Core support](support/README.md): configuration, metadata, YAML and HTML primitives.
- [UI contracts](ui/engine/README.md): neutral API, provider selection and adapter boundaries.
- [ReportLogger](reporting/ReportLogger.java): report operations independent of Extent.
- [StepLogger](reporting/StepLogger.java): step scopes, console output and report delegation.

[atf-reporting](../../../../../atf-reporting/README.md) owns the concrete TestNG listener and publication. Core retains the neutral [TestListener](reporting/listener/TestListener.java) compatibility facade.
Core public signatures remain independent of browser and reporting vendor SDKs.

## Verification

Run native Core checks and the affected cross-module regressions from an
isolated reactor copy. [Testing](../../../../../docs/testing/Testing.md) owns the
maintained commands and evidence rules.
