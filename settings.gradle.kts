rootProject.name = "gbox-launcher"

include(":app")

// Core
include(":core:common")
include(":core:designsystem")
include(":core:model")
include(":core:network")
include(":core:shizuku")
include(":core:telemetry")

// Features
include(":feature:dashboard")
include(":feature:processes")
include(":feature:performance")
include(":feature:nodes")
include(":feature:cloud")
include(":feature:tasks")
