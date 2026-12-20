"""portablemc, but the game writes its own plain log (NeoForge's normal log setup) straight to our output."""
import subprocess, sys
from portablemc import cli

def create(self, args, work_dir):
    return subprocess.Popen([a for a in args if not a.startswith('-Dlog4j.configurationFile')], cwd=work_dir, stderr=subprocess.STDOUT)

def wait(self, process):
    print('game exit code', process.wait(), flush=True)

cli.CliRunner.process_create = create
cli.CliRunner.process_wait = wait
cli.main(sys.argv[1:])
