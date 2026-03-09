# CI/CD Flow: Development Versions and Branch Handling

This document describes the branching strategy, versioning policy, and GitHub Actions CI/CD workflows used in this project.

## Branches

The project follows [GitFlow](https://www.atlassian.com/git/tutorials/comparing-workflows/gitflow-workflow) branching:

| Branch Pattern | Purpose |
|---------------|---------|
| `develop` | Main development branch — latest sources of the active version |
| `feature/JNG-NUMBER_summary` | Feature branches based on `develop` |
| `release/X.Y.Z` or `X_Y_betaN` | Release branches cut from `develop` |
| `bugfix/JNG-NUMBER_summary` | Bug fixes based on release branches (must also be applied to `develop`) |
| `support/JNG-NUMBER_summary` | Support branches for previous releases |
| `master` | Latest released sources |
| `hotfix/JNG-NUMBER_summary` | Emergency fixes applied to both `master` and `release` branches |

```mermaid
gitGraph
    commit id: "initial"
    branch develop
    checkout develop
    commit id: "dev-1"
    branch feature/JNG-1
    commit id: "feat-1a"
    commit id: "feat-1b"
    checkout develop
    merge feature/JNG-1
    commit id: "dev-2"
    branch feature/JNG-2
    commit id: "feat-2a"
    checkout develop
    merge feature/JNG-2
    branch release/1.0-beta1
    commit id: "release-prep"
    branch bugfix/JNG-3
    commit id: "bugfix"
    checkout release/1.0-beta1
    merge bugfix/JNG-3
    checkout master
    merge release/1.0-beta1 tag: "v1.0"
    checkout develop
    commit id: "dev-3"
```

## Version Numbers

Versioning follows semantic versioning with these rules:

| Event | Version Change |
|-------|---------------|
| Start a `feature/` branch | No change — inherits from `develop` |
| Cut a release branch from `develop` | 2nd number (minor) incremented on `develop` |
| Start a `bugfix/` branch | No change — applied on release branch before merge to `master` |
| Start a `support/` branch | 3rd number (patch) incremented |
| Start a `hotfix/` branch | 4th number incremented; applied to both release and `master` |

Development builds on `develop` and `increment/*` branches use a timestamp-based version format:

```
{major}.{minor}.{patch}.{YYYYMMDD_HHmmss}_{commitId}_{branchName}
```

Release builds on `master` and `release/*` branches use the plain version from `pom.xml` (without `-SNAPSHOT`).

## GitHub Actions Workflows

### build.yml — Main Build Pipeline

This is the primary workflow that builds, tests, deploys, and tags every push and pull request.

```mermaid
flowchart TD
    Trigger["Push to develop\nor PR to develop/master/increment/release"]
    Trigger --> BranchCheck{"Branch type?"}

    BranchCheck -->|"master, release/*"| VersionPOM["Version from pom.xml\n(no -SNAPSHOT)"]
    BranchCheck -->|"develop, increment/*"| VersionTS["Version = major.minor.patch\n.timestamp_commitId_branch"]

    VersionPOM --> Build["mvn deploy\n(sign-artifacts, release-judong)"]
    VersionTS --> Build

    Build --> Tag["Create git tag\nv{version}"]
    Tag --> MergeCheck{"increment/* or\nrelease/* branch?"}

    MergeCheck -->|Yes| MergeTag["Create tag\nmerge-pr/{version}"]
    MergeTag --> TriggerMerge["Triggers\nmerge-pr-tagged.yml"]
    MergeCheck -->|No| DevelopCheck{"develop branch?"}

    DevelopCheck -->|Yes| Changelog["Build changelog"]
    Changelog --> Release["Create GitHub\npre-release"]
    DevelopCheck -->|No| Done["Done"]
```

### merge-pr-tagged.yml — PR Merge Automation

Triggered by `merge-pr/*` tags. Routes the merge based on version format:

```mermaid
flowchart TD
    Trigger["Push to merge-pr/* tag"]
    Trigger --> Extract["Extract version from tag"]
    Extract --> FormatCheck{"Version format?"}

    FormatCheck -->|"major.minor.patch\n(release)"| MergeMaster["Merge PR to master"]
    MergeMaster --> TriggerRelease["Triggers\ncreate-release-on-master.yml"]

    FormatCheck -->|"Other\n(increment)"| SquashDevelop["Squash PR to develop"]
    SquashDevelop --> TriggerBuild["Triggers build.yml"]

    MergeMaster --> Cleanup["Delete merge-pr/ tag"]
    SquashDevelop --> Cleanup
```

### release.yml — Release Management

Manually triggered. Creates release and version-increment PRs:

```mermaid
flowchart TD
    Trigger["Manual trigger\n(optional version input)"]
    Trigger --> VersionCheck{"Version = 'auto'?"}

    VersionCheck -->|Yes| FromPOM["Use version from pom.xml\n(strip -SNAPSHOT)"]
    VersionCheck -->|No| Given["Use given version"]

    FromPOM --> CalcNext["Next version =\nqualifier + 1"]
    Given --> CalcNext

    CalcNext --> ReleasePR["Create PR to master\nbranch: release/v{version}\nwith release version"]
    CalcNext --> IncrementPR["Create PR to develop\nbranch: increment/v{version}\nwith next version + -SNAPSHOT"]

    ReleasePR --> BuildTrigger1["Triggers build.yml"]
    IncrementPR --> BuildTrigger2["Triggers build.yml"]
```

### create-release-on-master.yml — Master Release

Triggered on push to `master`. Creates a GitHub release with auto-generated changelog.

### Other Workflows

| Workflow | Purpose |
|----------|---------|
| `build-dependabot.yml` | Handles Dependabot pull requests |
| `bump-version.yml` | Version bumping utility |
| `delete-old-draft-releases.yml` | Cleans up stale draft releases |
| `jira-description-to-pr.yml` | Copies JIRA ticket description into PR body |
| `sync-labels.yml` | Synchronizes GitHub issue/PR labels |

## Development Rules

> **Important:** There is no commit without a JIRA ticket number. Every pull request and commit must reference a `JNG-xxx` ticket.

Issue tracking is managed through [JIRA](https://blackbelt.atlassian.net/jira/dashboards).
