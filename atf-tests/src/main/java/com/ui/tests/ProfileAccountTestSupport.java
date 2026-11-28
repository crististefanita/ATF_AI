package com.ui.tests;

import com.ui.runtime.BaseTestUI;
import com.ui.support.component.ProfileAccountComponent;
import com.ui.support.validation.ProfileAccountValidation;

abstract class ProfileAccountTestSupport extends BaseTestUI {
    protected final ProfileAccountComponent account = new ProfileAccountComponent();
    protected final ProfileAccountValidation verify = new ProfileAccountValidation();
}
