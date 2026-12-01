package com.potential.kmpuserlist.features.user_list.data.source

import com.potential.kmpuserlist.features.user_list.testdoubles.FakeUserLocalSource

class FakeUserLocalSourceTest : UserLocalSourceContract() {
    override fun createSource(): UserLocalSource = FakeUserLocalSource()
}
