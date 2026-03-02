# CI Flow — Development Versions and Branch Handling

## Branch Strategy

The project follows [GitFlow](https://www.atlassian.com/git/tutorials/comparing-workflows/gitflow-workflow). All branches map to specific roles in the release lifecycle.

```mermaid
gitGraph
    commit id: "initial"
    branch develop
    commit id: "dev-1"
    branch feature/JNG-1
    commit id: "feat-1"
    commit id: "feat-2"
    checkout develop
    merge feature/JNG-1 id: "merge-feat"
    commit id: "dev-2"
    branch release/1.0-beta1
    commit id: "rc-1"
    branch bugfix/JNG-4
    commit id: "bugfix"
    checkout release/1.0-beta1
    merge bugfix/JNG-4 id: "merge-bugfix"
    checkout develop
    merge release/1.0-beta1 id: "merge-release"
    checkout master
    merge release/1.0-beta1 id: "release-1.0"
```

### Branch Types

| Branch Pattern | Base | Purpose |
|----------------|------|---------|
| `develop` | — | Main development branch with latest sources of the active version |
| `feature/JNG-NNN_summary` | `develop` | New features for the current version |
| `release/X.Y-betaN` or `X_Y_betaN` | `develop` | Stabilization branches for a release (`release/` prefix reserved for CI) |
| `bugfix/JNG-NNN_summary` | release branch | Bug fixes applied during release testing; must also be applied to newer versions |
| `support/JNG-NNN_summary` | release branch | Minor changes for a previous release; merged back to release branch |
| `hotfix/JNG-NNN_summary` | `master` | Critical fixes applied to both `master` and `develop` |
| `master` | — | Latest released sources of the active version |

## Version Numbering

Versions follow semantic versioning with these rules:

| Event | Version Change |
|-------|---------------|
| Start a `feature/` branch | No change |
| Start a `release/` branch | Bump 2nd number on `develop` |
| Start a `bugfix/` branch | No change (applied to release branch) |
| Start a `support/` branch | Bump 3rd number |
| Start a `hotfix/` branch | Bump 4th number |

## GitHub Actions Workflows

### build.yml — Main Build

Triggered on pushes to `develop` and pull requests to `develop`, `master`, `increment/*`, or `release/*`.

```mermaid
flowchart TD
    trigger["Push to develop<br/>or PR to develop/master/increment/release"]
    check{"Base branch?"}
    ver_release["Version from pom.xml<br/>(without -SNAPSHOT)"]
    ver_dev["Version: major.minor.qualifier<br/>.date_commitId_branch"]
    build["Build and deploy to Nexus"]
    tag["Create git tag v&lt;version&gt;"]
    check_pr{"Base branch type?"}
    merge_tag["Create tag merge-pr/&lt;version&gt;"]
    trigger_merge["Trigger merge-pr-tagged.yml"]
    check_dev{"Base = develop?"}
    changelog["Build change log"]
    gh_release["Create GitHub prerelease"]
    done["Done"]

    trigger --> check
    check -->|master, release/*| ver_release
    check -->|develop, increment/*| ver_dev
    ver_release --> build
    ver_dev --> build
    build --> tag
    tag --> check_pr
    check_pr -->|increment/*, release/*| merge_tag
    merge_tag --> trigger_merge
    check_pr -->|other| check_dev
    trigger_merge --> check_dev
    check_dev -->|yes| changelog
    changelog --> gh_release
    gh_release --> done
    check_dev -->|no| done
```

### merge-pr-tagged.yml

Triggered when a `merge-pr/*` tag is pushed. Routes the merge based on version format:

```mermaid
flowchart TD
    trigger["Tag push: merge-pr/*"]
    extract["Extract version from tag"]
    check{"Version format?"}
    merge_master["Merge PR to master"]
    trigger_release["Trigger create-release-on-master.yml"]
    squash_develop["Squash PR to develop"]
    trigger_build["Trigger build.yml"]
    cleanup["Delete merge-pr/ tag"]

    trigger --> extract --> check
    check -->|"major.minor.qualifier<br/>(release)"| merge_master
    merge_master --> trigger_release
    check -->|"other<br/>(increment)"| squash_develop
    squash_develop --> trigger_build
    trigger_release --> cleanup
    trigger_build --> cleanup
```

### create-release-on-master.yml

Triggered on push to `master`. Creates a GitHub release with a generated change log.

### release.yml

Manually triggered with a version parameter (`'auto'` or a specific `major.minor.qualifier`):

```mermaid
flowchart TD
    trigger["Manual trigger with version"]
    check{"Version = 'auto'?"}
    auto["Read version from pom.xml<br/>(strip -SNAPSHOT)"]
    manual["Use given version"]
    next["Calculate next version<br/>(qualifier + 1)"]
    pr_master["Create PR on master<br/>with release version"]
    pr_develop["Create PR on develop<br/>with next version"]
    build1["Trigger build.yml"]
    build2["Trigger build.yml"]

    trigger --> check
    check -->|yes| auto
    check -->|no| manual
    auto --> next
    manual --> next
    next --> pr_master
    next --> pr_develop
    pr_master --> build1
    pr_develop --> build2
```

## Development Rules

> **Important:** Every commit must reference a JIRA ticket number. Use `JNG-xxx` in your commit messages and PR titles. Issue tracking is done in [JIRA](https://blackbelt.atlassian.net/jira/dashboards).
