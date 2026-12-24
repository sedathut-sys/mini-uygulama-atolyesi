"""Pure, deterministic controller. No network access, no arbitrary execution.
Caller must verify the GitHub event's identity, source repository, and the approved
roadmap hash before using apply(). State changes must be persisted with a CAS.
"""
from dataclasses import dataclass, field
from uuid import UUID
from typing import Optional

TERMINAL = {"STOPPED","DONE","BLOCKED"}
class Refused(ValueError): pass

def uuid_ok(s):
    try: return str(UUID(s)) == s
    except (ValueError, TypeError, AttributeError): return False

@dataclass(frozen=True)
class Task:
    id: str
    dependencies: tuple[str, ...] = ()
    evidence_required: tuple[str, ...] = ()
    director_review: bool = False

@dataclass(frozen=True)
class Plan:
    project: str
    revision: int
    approved: bool
    tasks: tuple[Task, ...]
    max_minutes: int = 600
    max_tasks: int = 200
    def __post_init__(self):
        if not self.project or self.revision < 1 or not 1 <= len(self.tasks) <= 200: raise Refused("invalid plan")
        if not 1 <= self.max_minutes <= 600 or not 1 <= self.max_tasks <= 200: raise Refused("invalid caps")
        seen = set()
        for t in self.tasks:
            if not t.id or t.id in seen or any(d not in seen for d in t.dependencies) or not t.evidence_required: raise Refused("plan ordering, duplicate task, or missing evidence")
            seen.add(t.id)

@dataclass
class Run:
    plan: Plan
    run_id: str
    deadline: int
    target: int
    status: str = "RUNNING"
    completed: set[str] = field(default_factory=set)
    active: Optional[str] = None
    last_reason: str = ""
    seen: set[str] = field(default_factory=set)
    last_command_nonce: str = ""
    stop_requested: bool = False
    sequence: int = 1
    def _bump(self): self.sequence += 1
    def _limit(self, now):
        if self.stop_requested:
            if self.active is None: self.status="STOPPED"; self.last_reason="STOP"
            return True
        if now >= self.deadline:
            if self.active is None: self.status="DONE"; self.last_reason="TIME_LIMIT"
            return True
        if len(self.completed) >= min(self.target,len(self.plan.tasks)):
            if self.active is None: self.status="DONE"; self.last_reason="TASK_LIMIT_OR_PLAN_END"
            return True
        return False
    @classmethod
    def start(cls, plan, run_id, nonce, minutes, tasks, now, *, actor_verified):
        if not actor_verified or not plan.approved or not uuid_ok(run_id) or not uuid_ok(nonce): raise Refused("unverified start")
        if not 1 <= minutes <= plan.max_minutes or not 1 <= tasks <= plan.max_tasks: raise Refused("limits outside approved plan")
        return cls(plan,run_id,now+minutes*60,tasks,seen={nonce},last_command_nonce=nonce)
    def control(self, action, nonce, now, *, actor_verified):
        if not actor_verified or not uuid_ok(nonce): raise Refused("unverified control")
        if nonce in self.seen:return False
        if action=="STOP" and self.status not in {"STOPPED","DONE"}:
            self.stop_requested=True
            if self.active is None:self.status="STOPPED";self.last_reason="STOP"
        elif action=="PAUSE" and self.status=="RUNNING":self.status="PAUSED"
        elif action=="RESUME" and self.status=="PAUSED" and not self.stop_requested:
            if not self._limit(now):self.status="RUNNING"
        else:raise Refused("illegal transition")
        self.seen.add(nonce);self.last_command_nonce=nonce;self._bump();return True
    def next_task(self,now):
        if self.active is not None:return None     # single active task
        if self._limit(now):self._bump();return None
        if self.status!="RUNNING":return None
        for t in self.plan.tasks:
            if t.id not in self.completed and all(d in self.completed for d in t.dependencies):
                if t.director_review:self.status="BLOCKED";self.last_reason="DIRECTOR_REVIEW";self._bump();return None
                self.active=t.id;self._bump();return t.id
        self.status="DONE";self.last_reason="PLAN_END";self._bump();return None
    def finish(self,task_id,passed,evidence,now,*,evidence_verified):
        if self.active!=task_id:raise Refused("result does not match active task")
        task=next(t for t in self.plan.tasks if t.id==task_id)
        self.active=None
        if passed and evidence_verified and all(isinstance(evidence.get(k),str) and evidence[k].strip() for k in task.evidence_required):
            self.completed.add(task_id);self._limit(now)
        else:
            self.status="STOPPED" if self.stop_requested else "BLOCKED";self.last_reason="FAILED_OR_UNVERIFIED"
        self._bump()
