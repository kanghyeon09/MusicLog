function RecordDetail({ record, user, onBack }) {
  const cover = record.photo || record.track.artworkUrl100
  const albumCover = record.photo ? record.track.artworkUrl100 : ''
  const displayName = user?.nickName || user?.nickname || record.authorName || '사용자'
  const loginId = user?.loginId || record.authorId || 'user'

  return (
    <main className="record-detail-page">
      <section
        aria-label="기록 사진 및 앨범 커버"
        className="record-detail__hero"
        style={cover ? { '--record-detail-cover': `url("${cover}")` } : undefined}
      >
        <button
          aria-label="홈으로 돌아가기"
          className="record-detail__back"
          onClick={onBack}
          type="button"
        >
          ← 홈
        </button>
        {albumCover && <img alt="앨범 커버" className="record-detail__album-cover" src={albumCover} />}
      </section>

      <article className="record-detail">
        <div aria-label={`${displayName} 프로필`} className="record-detail__profile">
          {user?.profileImageUrl ? (
            <img alt="" src={user.profileImageUrl} />
          ) : (
            <span>{displayName.slice(0, 1)}</span>
          )}
        </div>

        <div className="record-detail__content">
          <header className="record-detail__user">
            <h1>{displayName}</h1>
            <p>@{loginId}</p>
          </header>
          <section className="record-detail__entry" aria-label="기록 내용">
            <h2>{record.title || '제목 없음'}</h2>
            <p className="record-detail__meta">
              <span>{record.date}</span>
              {record.emotion && <span>{record.emotion}</span>}
            </p>
            <p className="record-detail__track">
              {record.track.trackName} · {record.track.artistName}
            </p>
            {record.comment && <p className="record-detail__comment">{record.comment}</p>}
          </section>
        </div>
      </article>
    </main>
  )
}

export default RecordDetail
