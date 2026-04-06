/// <reference path="../global.d.ts"/>

namespace Entity {
  interface UserInformation {
    userId?: string
    userCode?: string
    accountId?: string
    sessionId?: string
    profileId?: string
    username: string
    fullName?: string
    phone?: string
    rolesNames: string[] | string
    rolesCodes: string[] | string
    roleCode?: string
    roleName?: string
    actorType?: string
    email?: string
    pictureUrl?: string
    roleSwitch?: string
    roleScreen?: string
  }
}
