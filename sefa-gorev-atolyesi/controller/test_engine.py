import unittest
from engine import Plan,Run,Task,Refused
from uuid import uuid4
def u(): return str(uuid4())
def plan(*,approved=True,review=False):
    return Plan("demo",1,approved,(Task("A",(),("report",)),Task("B",("A",),("commit",),review),Task("C",("B",),("report",))))
def run(p=None,n=3,m=5):return Run.start(p or plan(),u(),u(),m,n,0,actor_verified=True)
class Test(unittest.TestCase):
    def test_unverified_start(self):
        with self.assertRaises(Refused):Run.start(plan(),u(),u(),5,3,0,actor_verified=False)
    def test_unapproved(self):
        with self.assertRaises(Refused):run(plan(approved=False))
    def test_limit(self):
        with self.assertRaises(Refused):run(n=201)
    def test_duplicate(self):
        with self.assertRaises(Refused):Plan("x",1,True,(Task("a",(),("report",)),Task("a",(),("r",))))
    def test_dependency(self):
        with self.assertRaises(Refused):Plan("x",1,True,(Task("a",("b",),("report",)),))
    def test_single_active(self):
        r=run();self.assertEqual(r.next_task(0),"A");self.assertIsNone(r.next_task(1))
    def test_wrong_result(self):
        r=run();r.next_task(0)
        with self.assertRaises(Refused):r.finish("B",True,{"commit":"x"},1,evidence_verified=True)
    def test_unverified_evidence(self):
        r=run();r.next_task(0);r.finish("A",True,{"report":"r"},1,evidence_verified=False)
        self.assertEqual(r.status,"BLOCKED");self.assertEqual(len(r.completed),0)
    def test_missing_evidence(self):
        r=run();r.next_task(0);r.finish("A",True,{},1,evidence_verified=True);self.assertEqual(r.status,"BLOCKED")
    def test_pass_and_limit(self):
        r=run(n=1);r.next_task(0);r.finish("A",True,{"report":"r"},1,evidence_verified=True)
        self.assertEqual(r.status,"DONE");self.assertEqual(r.completed,{"A"})
    def test_time_limit(self):
        r=run(m=1);self.assertIsNone(r.next_task(60));self.assertEqual(r.status,"DONE")
    def test_pause_resume(self):
        r=run();r.control("PAUSE",u(),0,actor_verified=True);self.assertIsNone(r.next_task(1));r.control("RESUME",u(),1,actor_verified=True);self.assertEqual(r.next_task(1),"A")
    def test_stop_active(self):
        r=run();r.next_task(0);r.control("STOP",u(),1,actor_verified=True);r.finish("A",True,{"report":"r"},2,evidence_verified=True);self.assertEqual(r.status,"STOPPED");self.assertIsNone(r.next_task(3))
    def test_nonce_duplicate(self):
        r=run();nonce=u();self.assertTrue(r.control("PAUSE",nonce,0,actor_verified=True));self.assertFalse(r.control("PAUSE",nonce,0,actor_verified=True))
    def test_review(self):
        r=run(plan(review=True));r.next_task(0);r.finish("A",True,{"report":"r"},1,evidence_verified=True);self.assertIsNone(r.next_task(1));self.assertEqual(r.last_reason,"DIRECTOR_REVIEW")
    def test_unauthorized_control(self):
        r=run()
        with self.assertRaises(Refused):r.control("STOP",u(),0,actor_verified=False)
    def test_expiry_while_active(self):
        r=run(m=1);r.next_task(0);r.finish("A",True,{"report":"r"},61,evidence_verified=True);self.assertEqual(r.status,"DONE");self.assertIsNone(r.next_task(62))
if __name__=="__main__": unittest.main()
