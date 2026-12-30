"""Run the database-free portfolio checks; install JDK 17+, Python 3.10+, Node 20+, g++."""
from pathlib import Path
import subprocess
import sys
import tempfile
ROOT=Path(__file__).resolve().parent
projects=ROOT/"projects"
checks=[
 ("renovation-services",["java","RenovationApp.java","--test"]),
 ("renovation-database",[sys.executable,"test_database.py"]),
 ("apex-inventory",["java","ApexInventory.java","--test"]),
 ("sql-business-analytics",[sys.executable,"test_analytics.py"]),
 ("mongodb-inventory",["node","--check","inventory.js"]),
 ("mongodb-inventory",["node","test_fixture.js"]),
 ("web-project-tracker",["node","test_model.mjs"]),
 ("web-project-tracker",["node","--check","app.mjs"]),
 ("python-delivery-analytics",[sys.executable,"test_scorecard.py"]),
 ("java-health-api",["java","HealthApi.java","--test"]),
]
def run(project,command):
    print(f"\n=== {project}: {' '.join(str(i) for i in command)} ===",flush=True)
    subprocess.run(command,cwd=projects/project,check=True)
try:
    for project,command in checks:run(project,command)
    with tempfile.TemporaryDirectory() as folder:
        exe=Path(folder)/("library-manager.exe" if sys.platform=="win32" else "library-manager")
        run("cpp-library-manager",["g++","-std=c++17","-Wall","-Wextra","-Werror","-pedantic","main.cpp","-o",str(exe)])
        run("cpp-library-manager",[str(exe),"--test"])
except (OSError,subprocess.CalledProcessError) as e:
    print("Check failed:",e,file=sys.stderr);raise SystemExit(1)
print("\nAll portable checks passed. Live MySQL/MongoDB and browser integration checks are separate.")
