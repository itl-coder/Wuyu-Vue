/**
 * 图标注册表 —— IconPicker 和表格渲染共享
 *
 * 使用方式：
 * - IconPicker 组件使用此注册表展示可选图标
 * - 表格中通过 `getIconComponent(name)` 获取组件引用进行渲染
 */
import { markRaw } from 'vue'
import {
  HomeFilled, Menu, Grid, List, Switch, Link, Share,
  Folder, FolderOpened, Document, Files, Notebook, Tickets, Collection,
  User, UserFilled, Avatar, Management, Service,
  Lock, Key, TurnOff,
  Edit, Delete, Plus, CirclePlus, Search, Refresh,
  Message, ChatLineSquare, Bell, ChatDotRound, Comment,
  Setting, Tools, SetUp, MagicStick, Operation,
  DataAnalysis, TrendCharts, PieChart, Histogram,
  Picture, PictureFilled, VideoCamera, Camera,
  ShoppingCart, Goods, PriceTag, CreditCard, Coin, Wallet, Present,
  WarningFilled, InfoFilled, CircleCheckFilled, SuccessFilled, CircleCloseFilled,
  Timer, Clock, Calendar,
  Monitor, Platform, Connection, Star, StarFilled, View, Hide, Expand, Fold,
  FullScreen, Rank, Medal, Trophy, Briefcase, Box, Guide, Reading, Upload, Download,
} from '@element-plus/icons-vue'
import type { Component } from 'vue'

export interface IconItem {
  name: string
  component: Component
}

/** 全部可选图标（75 个常用 Element Plus 图标） */
export const ICON_REGISTRY: IconItem[] = [
  { name: 'HomeFilled', component: markRaw(HomeFilled) },
  { name: 'Menu', component: markRaw(Menu) },
  { name: 'Grid', component: markRaw(Grid) },
  { name: 'List', component: markRaw(List) },
  { name: 'Switch', component: markRaw(Switch) },
  { name: 'Link', component: markRaw(Link) },
  { name: 'Share', component: markRaw(Share) },
  { name: 'Folder', component: markRaw(Folder) },
  { name: 'FolderOpened', component: markRaw(FolderOpened) },
  { name: 'Document', component: markRaw(Document) },
  { name: 'Files', component: markRaw(Files) },
  { name: 'Notebook', component: markRaw(Notebook) },
  { name: 'Tickets', component: markRaw(Tickets) },
  { name: 'Collection', component: markRaw(Collection) },
  { name: 'User', component: markRaw(User) },
  { name: 'UserFilled', component: markRaw(UserFilled) },
  { name: 'Avatar', component: markRaw(Avatar) },
  { name: 'Management', component: markRaw(Management) },
  { name: 'Service', component: markRaw(Service) },
  { name: 'Lock', component: markRaw(Lock) },
  { name: 'Key', component: markRaw(Key) },
  { name: 'TurnOff', component: markRaw(TurnOff) },
  { name: 'Edit', component: markRaw(Edit) },
  { name: 'Delete', component: markRaw(Delete) },
  { name: 'Plus', component: markRaw(Plus) },
  { name: 'CirclePlus', component: markRaw(CirclePlus) },
  { name: 'Search', component: markRaw(Search) },
  { name: 'Refresh', component: markRaw(Refresh) },
  { name: 'Message', component: markRaw(Message) },
  { name: 'ChatLineSquare', component: markRaw(ChatLineSquare) },
  { name: 'Bell', component: markRaw(Bell) },
  { name: 'ChatDotRound', component: markRaw(ChatDotRound) },
  { name: 'Comment', component: markRaw(Comment) },
  { name: 'Setting', component: markRaw(Setting) },
  { name: 'Tools', component: markRaw(Tools) },
  { name: 'SetUp', component: markRaw(SetUp) },
  { name: 'MagicStick', component: markRaw(MagicStick) },
  { name: 'Operation', component: markRaw(Operation) },
  { name: 'DataAnalysis', component: markRaw(DataAnalysis) },
  { name: 'TrendCharts', component: markRaw(TrendCharts) },
  { name: 'PieChart', component: markRaw(PieChart) },
  { name: 'Histogram', component: markRaw(Histogram) },
  { name: 'Picture', component: markRaw(Picture) },
  { name: 'PictureFilled', component: markRaw(PictureFilled) },
  { name: 'VideoCamera', component: markRaw(VideoCamera) },
  { name: 'Camera', component: markRaw(Camera) },
  { name: 'ShoppingCart', component: markRaw(ShoppingCart) },
  { name: 'Goods', component: markRaw(Goods) },
  { name: 'PriceTag', component: markRaw(PriceTag) },
  { name: 'CreditCard', component: markRaw(CreditCard) },
  { name: 'Coin', component: markRaw(Coin) },
  { name: 'Wallet', component: markRaw(Wallet) },
  { name: 'Present', component: markRaw(Present) },
  { name: 'WarningFilled', component: markRaw(WarningFilled) },
  { name: 'InfoFilled', component: markRaw(InfoFilled) },
  { name: 'CircleCheckFilled', component: markRaw(CircleCheckFilled) },
  { name: 'SuccessFilled', component: markRaw(SuccessFilled) },
  { name: 'CircleCloseFilled', component: markRaw(CircleCloseFilled) },
  { name: 'Timer', component: markRaw(Timer) },
  { name: 'Clock', component: markRaw(Clock) },
  { name: 'Calendar', component: markRaw(Calendar) },
  { name: 'Monitor', component: markRaw(Monitor) },
  { name: 'Platform', component: markRaw(Platform) },
  { name: 'Connection', component: markRaw(Connection) },
  { name: 'Star', component: markRaw(Star) },
  { name: 'StarFilled', component: markRaw(StarFilled) },
  { name: 'View', component: markRaw(View) },
  { name: 'Hide', component: markRaw(Hide) },
  { name: 'Expand', component: markRaw(Expand) },
  { name: 'Fold', component: markRaw(Fold) },
  { name: 'FullScreen', component: markRaw(FullScreen) },
  { name: 'Rank', component: markRaw(Rank) },
  { name: 'Medal', component: markRaw(Medal) },
  { name: 'Trophy', component: markRaw(Trophy) },
  { name: 'Briefcase', component: markRaw(Briefcase) },
  { name: 'Box', component: markRaw(Box) },
  { name: 'Guide', component: markRaw(Guide) },
  { name: 'Reading', component: markRaw(Reading) },
  { name: 'Upload', component: markRaw(Upload) },
  { name: 'Download', component: markRaw(Download) },
]

/** 根据名称查找图标组件引用（表格渲染用） */
export function getIconComponent(name: string): Component | null {
  return ICON_REGISTRY.find((i) => i.name === name)?.component ?? null
}

/** 每页展示数量（5×5） */
export const ICON_PAGE_SIZE = 25
