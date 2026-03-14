package com.mitsubishielectric.ahu.efw.cms.demo;

import android.content.Intent;
import android.support.v4.app.Fragment;
import android.support.v7.app.AppCompatActivity;
import android.os.Bundle;

import com.mitsubishielectric.ahu.efw.cms.demo.testcases.TestCaseEndListener;
import com.mitsubishielectric.ahu.efw.cms.demo.testcases.TestCaseFragment;
import com.mitsubishielectric.ahu.efw.cms.demo.testcases.TestCaseContent;

public class TestCaseActivity extends AppCompatActivity implements
        TestCaseFragment.OnListFragmentInteractionListener, TestCaseEndListener {

    private TestCaseFragment mRootFragment = new TestCaseFragment();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.test_case_activity);
        if (savedInstanceState == null) {
            setFragment(mRootFragment);
        }

        findViewById(R.id.testcase_back_button).setOnClickListener(l -> setFragment(mRootFragment));
        findViewById(R.id.testcase_back_button).setOnLongClickListener(v -> {
            startMainActivity();
            return false;
        });
    }

    @Override
    public void onListFragmentInteraction(TestCaseContent.TestCaseItem item) {
        setFragment(item.getFragment());
    }

    @Override
    public void onTestCaseEnd() {
        setFragment(mRootFragment);
    }

    private void setFragment(Fragment f) {
        getSupportFragmentManager().beginTransaction()
                .replace(R.id.testCaseContainer, f)
                .commitNow();
    }

    private void startMainActivity() {
        Intent intent = new Intent(TestCaseActivity.this, MainActivity.class);
        startActivity(intent);
    }
}
